package com.ruoyi.system.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.domain.AiChatMessage;
import com.ruoyi.system.domain.AiChatSession;
import com.ruoyi.system.service.IAiChatMessageService;
import com.ruoyi.system.service.IAiChatSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * AI 聊天控制层 (适配豆包流式输出 + PostgreSQL 数据库持久化)
 */
@RestController
@RequestMapping("/ai")
public class AiChatController extends BaseController {

    @Value("${doubao.apiKey:}")
    private String apiKey;

    @Value("${doubao.apiUrl:https://ark.cn-beijing.volces.com/api/v3/chat/completions}")
    private String apiUrl;

    @Value("${doubao.model:}")
    private String model;

    @Autowired
    private IAiChatSessionService sessionService;

    @Autowired
    private IAiChatMessageService messageService;

    /**
     * 1. 获取当前用户的历史会话列表
     */
    @GetMapping("/session/list")
    public AjaxResult getSessionList() {
        AiChatSession query = new AiChatSession();
        // 获取若依当前登录用户 ID
        query.setUserId(SecurityUtils.getUserId());
        List<AiChatSession> list = sessionService.selectAiChatSessionList(query);
        return AjaxResult.success(list);
    }

    /**
     * 2. 创建新对话
     */
    @PostMapping("/session/create")
    public AjaxResult createSession(@RequestBody AiChatSession session) {
        session.setUserId(SecurityUtils.getUserId());
        sessionService.insertAiChatSession(session);
        return AjaxResult.success(session);
    }

    /**
     * 3. 删除对话 (逻辑删除)
     */
    @DeleteMapping("/session/{sessionId}")
    public AjaxResult removeSession(@PathVariable Long sessionId) {
        return toAjax(sessionService.deleteAiChatSessionBySessionId(sessionId));
    }

    /**
     * 4. 获取某个会话的所有历史消息
     */
    @GetMapping("/message/list/{sessionId}")
    public AjaxResult getMessageList(@PathVariable Long sessionId) {
        AiChatMessage query = new AiChatMessage();
        query.setSessionId(sessionId);
        List<AiChatMessage> list = messageService.selectAiChatMessageList(query);
        return AjaxResult.success(list);
    }

    /**
     * 5. 流式对话接口 (核心：请求大模型 + 异步存入数据库)
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(@RequestBody String jsonStr) {
        // 设置 0 表示永不超时，直到连接关闭
        SseEmitter emitter = new SseEmitter(0L);

        JSONObject input = JSON.parseObject(jsonStr);
        String userMessage = input.getString("message");
        Long sessionId = input.getLong("sessionId"); // 接收前端传来的会话ID

        // 异步执行，不阻塞主线程
        new Thread(() -> {
            try {
                // 【步骤 A】：将用户的提问存入数据库
                AiChatMessage userDbMsg = new AiChatMessage();
                userDbMsg.setSessionId(sessionId);
                userDbMsg.setRole("user");
                userDbMsg.setContent(userMessage);
                messageService.insertAiChatMessage(userDbMsg);

                // 【步骤 B】：构建发给豆包大模型的请求体
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", model);
                requestBody.put("stream", true); // 开启流式输出模式

                JSONArray messages = new JSONArray();
                // 1. 系统提示词
                JSONObject sysMsg = new JSONObject();
                sysMsg.put("role", "system");
                sysMsg.put("content", "你是一个由豆包大模型驱动的AI助手。");
                messages.add(sysMsg);

                // 2. 将当前用户的话加入上下文
                // (如果需要AI有记忆，可以在这里通过 messageService 把历史消息查出来 add 进去)
                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", userMessage);
                messages.add(userMsg);

                requestBody.put("messages", messages);

                // 【步骤 C】：发起 HTTP 请求
                URL url = new URL(apiUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + apiKey);
                conn.setDoOutput(true);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(requestBody.toJSONString().getBytes(StandardCharsets.UTF_8));
                }

                // 用于拼接 AI 的完整回复，方便最后存库
                StringBuilder aiFullResponse = new StringBuilder();

                // 【步骤 D】：读取流式数据并实时推给前端
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.startsWith("data: ")) {
                            String data = line.substring(6).trim();
                            if ("[DONE]".equals(data)) {
                                break;
                            }
                            JSONObject json = JSON.parseObject(data);
                            JSONArray choices = json.getJSONArray("choices");
                            if (choices != null && !choices.isEmpty()) {
                                JSONObject delta = choices.getJSONObject(0).getJSONObject("delta");
                                String content = delta.getString("content");
                                if (content != null) {
                                    aiFullResponse.append(content);
                                    // 使用 JSON 包装 content，完美保护换行符和空格！
                                    JSONObject out = new JSONObject();
                                    out.put("content", content);
                                    emitter.send(out.toJSONString());
                                }
                            }
                        }
                    }
                }

                // 【步骤 E】：流式读取结束后，将 AI 的完整回复存入数据库
                AiChatMessage aiDbMsg = new AiChatMessage();
                aiDbMsg.setSessionId(sessionId);
                aiDbMsg.setRole("assistant");
                aiDbMsg.setContent(aiFullResponse.toString());
                messageService.insertAiChatMessage(aiDbMsg);

                // 【步骤 F】：如果是新对话，用用户的第一句话作为标题
                updateSessionTitle(sessionId, userMessage);

                // 发送完毕，正常结束连接
                emitter.complete();
            } catch (Exception e) {
                e.printStackTrace();
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;
    }

    /**
     * 辅助方法：动态更新会话标题
     */
    private void updateSessionTitle(Long sessionId, String userMessage) {
        if (sessionId == null) return;
        AiChatSession session = sessionService.selectAiChatSessionById(sessionId);
        // 如果标题还是默认的 "新对话 xxx"，则将其更新为用户提问的摘要
        if (session != null && session.getTitle() != null && session.getTitle().startsWith("新对话")) {
            // 截取前10个字作为标题
            String newTitle = userMessage.length() > 10 ? userMessage.substring(0, 10) + "..." : userMessage;
            session.setTitle(newTitle);
            sessionService.updateAiChatSession(session);
        }
    }
}