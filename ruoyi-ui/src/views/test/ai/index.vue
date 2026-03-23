<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="box-card" style="height: 100%;">
          <div slot="header" class="clearfix">
            <span>历史记录</span>
            <el-button style="float: right; padding: 3px 0" type="text" @click="createNewSession">
              + 新对话
            </el-button>
          </div>
          <div class="history-list">
            <div
              v-for="session in chatSessions"
              :key="session.sessionId"
              :class="['history-item', currentSessionId === session.sessionId ? 'active' : '']"
              @click="switchSession(session.sessionId)"
            >
              <i class="el-icon-chat-dot-round"></i> {{ session.title }}
              <i class="el-icon-delete delete-btn" @click.stop="deleteSession(session.sessionId)"></i>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="18">
        <el-card class="box-card">
          <div slot="header" class="clearfix">
            <span><i class="el-icon-chat-line-round"></i> DeepSeek 智能助手</span>
            <el-button style="float: right; padding: 3px 0" type="text" @click="clearChat">清空对话</el-button>
          </div>

          <div class="chat-content" ref="scrollBox">
            <div v-for="(msg, index) in messages" :key="index" :class="['msg-wrapper', msg.role]">
              <div class="msg-box shadow">
                <div class="role-label">{{ msg.role === 'user' ? '用户' : 'DeepSeek' }}</div>
                <div
                  :class="['text-body', (loading && index === messages.length - 1 && msg.role === 'assistant') ? 'typing' : '']"
                  v-html="formatText(msg.content)"
                >
                </div>
              </div>
            </div>
            <div v-if="loading" class="msg-wrapper assistant">
              <div class="msg-box">
                <div class="text-body"><i class="el-icon-loading"></i> AI 正在思考中...</div>
              </div>
            </div>
          </div>

          <div class="input-container">
            <div class="toolbar">
              <el-upload
                action="#"
                :auto-upload="false"
                :show-file-list="false"
                :on-change="handleImageUpload"
                accept="image/*"
                style="display: inline-block; margin-right: 10px;"
              >
                <el-button icon="el-icon-picture-outline" circle size="small" title="发送图片"></el-button>
              </el-upload>

              <el-button
                :type="isRecording ? 'danger' : 'default'"
                :icon="isRecording ? 'el-icon-loading' : 'el-icon-microphone'"
                circle
                size="small"
                @mousedown.native="startVoiceInput"
                @mouseup.native="stopVoiceInput"
                title="按住录音"
              ></el-button>
              <span v-if="isRecording" class="recording-hint">正在录音...</span>
            </div>
            <el-input
              type="textarea"
              :rows="4"
              placeholder="输入你的问题，按下回车或点击发送..."
              v-model="inputMsg"
              @keyup.enter.native="handleSend"
            >
            </el-input>
            <div class="btn-group">
              <el-button type="primary" icon="el-icon-position" @click="handleSend" :loading="loading">发送消息</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getToken } from "@/utils/auth";
// 引入我们刚刚抽离出去的 API 接口
import { listSession, addSession, delSession, listMessage } from "@/api/ai";
import { marked } from 'marked';
import hljs from 'highlight.js';
// 引入代码高亮的主题样式（这里用 github 主题，你也可以换成 atom-one-dark 等）
import 'highlight.js/styles/github.css';
// 全局配置 marked 解析器
marked.setOptions({
  renderer: new marked.Renderer(),
  highlight: function (code, lang) {
    try {
      // 1. 确保有语言标识，且 highlight.js 支持该语言
      const language = (lang && hljs.getLanguage(lang)) ? lang : 'plaintext';
      // 2. 调用高亮（这里兼容了 highlight.js 的新版语法）
      return hljs.highlight(code, { language }).value;
    } catch (e) {
      // 3. 【关键安全锁】如果半截代码解析报错，直接返回原文本，绝不让程序崩溃！
      console.warn("代码高亮解析中(等待闭合)...", e.message);
      return code;
    }
  },
  langPrefix: 'hljs language-',
  pedantic: false,
  gfm: true,
  breaks: true,
  sanitize: false,
  smartLists: true,
  smartypants: false,
  xhtml: false
});
export default {
  data() {
    return {
      inputMsg: '',
      loading: false,
      isRecording: false,
      recognition: null,
      chatSessions: [],
      currentSessionId: null,
      messages: [],
    };
  },
  mounted() {
    // 初始化语音识别
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (SpeechRecognition) {
      this.recognition = new SpeechRecognition();
      this.recognition.lang = 'zh-CN';
      this.recognition.continuous = true;
      this.recognition.onresult = (event) => {
        const result = event.results[event.results.length - 1][0].transcript;
        this.inputMsg += result;
      };
    }
    // 页面加载时从数据库读取历史记录
    this.loadHistory();
  },
  methods: {
    // 1. 读取历史记录 (调用 js 文件接口)
    async loadHistory() {
      try {
        const res = await listSession();
        if (res.code === 200) {
          this.chatSessions = res.data;
          // 【关键修改】：只有当当前没有选中的会话时，才去加载第一条
          if (this.chatSessions.length > 0 && !this.currentSessionId) {
            this.switchSession(this.chatSessions[0].sessionId);
          } else if (this.chatSessions.length === 0) {
            this.createNewSession();
          }
        }
      } catch (error) {
        console.error("获取会话列表失败:", error);
      }
    },

    // 2. 创建新对话 (调用 js 文件接口)
    async createNewSession() {
      try {
        const res = await addSession({ title: '新对话 ' + new Date().toLocaleTimeString() });
        if (res.code === 200) {
          this.chatSessions.unshift(res.data); // 插入到最前面
          this.switchSession(res.data.sessionId);
        }
      } catch (error) {
        this.$modal.msgError("创建对话失败");
      }
    },

    // 3. 切换对话 (调用 js 文件接口获取消息详情)
    async switchSession(sessionId) {
      if (this.loading) {
        return this.$message.warning("AI正在回复，请稍后再切换");
      }
      this.currentSessionId = sessionId;
      try {
        const res = await listMessage(sessionId);
        if (res.code === 200) {
          // 如果该会话还没有消息，给个默认欢迎语
          this.messages = res.data.length > 0 ? res.data : [{ role: 'assistant', content: '您好！我是智能助手，很高兴为您服务。' }];
          this.scrollToBottom();
        }
      } catch (error) {
        console.error("获取消息详情失败:", error);
      }
    },

    // 4. 删除对话 (调用 js 文件接口)
    async deleteSession(sessionId) {
      try {
        await delSession(sessionId);
        this.$modal.msgSuccess("删除成功");

        // 从本地列表中移除
        this.chatSessions = this.chatSessions.filter(s => s.sessionId !== sessionId);

        // 如果删除的是当前正在看的对话，则自动切换
        if (this.currentSessionId === sessionId) {
          this.messages = [];
          if (this.chatSessions.length > 0) {
            this.switchSession(this.chatSessions[0].sessionId);
          } else {
            this.createNewSession();
          }
        }
      } catch (error) {
        this.$modal.msgError("删除失败");
      }
    },

    // 清空当前界面对话提醒
    clearChat() {
      this.$message.warning("数据已保存在云端，如需清空请直接点击左侧垃圾桶删除该对话。");
    },

    formatText(text) {
      if (!text) return '';
      try {
        // 尝试解析 Markdown
        return marked.parse(text);
      } catch (error) {
        // 如果解析失败（比如流传输极度残缺时），返回原文作为降级方案
        console.warn("Markdown 解析等待中...", error.message);
        return text;
      }
    },

    async handleSend() {
      if (!this.inputMsg.trim() || this.loading) return;

      const userText = this.inputMsg.trim();
      this.messages.push({ role: 'user', content: userText });
      this.messages.push({ role: 'assistant', content: '' });
      const aiMsgIndex = this.messages.length - 1;

      this.inputMsg = '';
      this.loading = true;
      this.scrollToBottom();

      try {
        // 流式请求依然使用原生 fetch 保持最高效的流式读取
        const response = await fetch(process.env.VUE_APP_BASE_API + '/system/ai/chat/stream', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + getToken()
          },
          body: JSON.stringify({
            message: userText,
            sessionId: this.currentSessionId
          })
        });

        const reader = response.body.getReader();
        const decoder = new TextDecoder('utf-8');
        let buffer = ''; // 【关键新增】：数据缓冲区

        while (true) {
          const { done, value } = await reader.read();
          if (done) break;

          // 将新接收到的字节流解码并拼接到缓冲区
          // 注意加上 { stream: true }，防止特殊中文字符被从中间截断
          buffer += decoder.decode(value, { stream: true });

          // SSE 协议标准：每一个完整的数据事件都是以 \n\n 结束的
          const events = buffer.split('\n\n');

          // 【核心逻辑】：把最后一个可能被网络截断的、不完整的事件拿出来，放回缓冲区等待下一次拼接
          buffer = events.pop();

          // 遍历所有完整接收到的事件
          events.forEach(event => {
            const lines = event.split('\n');
            lines.forEach(line => {
              if (line.startsWith('data:')) {
                const dataStr = line.replace('data:', '').trim();

                if (dataStr && dataStr !== '[DONE]') {
                  try {
                    // 因为现在都是完整的包，JSON 解析不会再报错了
                    const parsed = JSON.parse(dataStr);
                    if (parsed.content) {
                      this.messages[aiMsgIndex].content += parsed.content;
                      this.scrollToBottom();
                    }
                  } catch (e) {
                    console.error("解析异常(极少发生):", dataStr, e);
                  }
                }
              }
            });
          });
        }
      } catch (error) {
        console.log(error);
        this.$modal.msgError("AI 响应异常");
      } finally {
        setTimeout(() => {
          this.loading = false;
          // AI 回复结束后，重新刷新一下左侧列表，获取最新生成的标题
          this.loadHistory();
        }, 1000);
      }
    },

    scrollToBottom() {
      this.$nextTick(() => {
        const div = this.$refs.scrollBox;
        div.scrollTop = div.scrollHeight;
      });
    },

    handleImageUpload(file) {
      const reader = new FileReader();
      reader.readAsDataURL(file.raw);
      reader.onload = () => {
        this.messages.push({
          role: 'user',
          content: `[图片预览]`,
          image: reader.result
        });
        this.$modal.msgSuccess("图片功能稍后可以在后端完善");
      };
    },

    startVoiceInput() {
      if (!this.recognition) {
        return this.$modal.msgError("您的浏览器不支持语音识别");
      }
      this.isRecording = true;
      this.recognition.start();
    },

    stopVoiceInput() {
      if (this.recognition) {
        this.isRecording = false;
        this.recognition.stop();
      }
    }
  }
};
</script>

<style scoped>
/* 样式部分完全保留你之前定义的内容，不作任何修改 */
.chat-content { height: 450px; overflow-y: auto; background: #fdfdfd; padding: 15px; border: 1px solid #f0f0f0; }
.msg-wrapper { display: flex; margin-bottom: 20px; }
.msg-wrapper.user { justify-content: flex-end; }
.msg-box { padding: 10px 15px; border-radius: 8px; max-width: 80%; }
.user .msg-box { background: #e1f3d8; color: #67c23a; }
.assistant .msg-box { background: #fff; border: 1px solid #ebeef5; }
.role-label { font-size: 11px; font-weight: bold; margin-bottom: 5px; color: #909399; }
.text-body {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
  word-break: break-all; }
.text-body b { color: #333; display: inline-block; margin-top: 5px; }
.input-container { margin-top: 15px; border-top: 1px solid #f0f0f0; padding-top: 10px; }
.btn-group { margin-top: 10px; text-align: right; }
.shadow { box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1); }
.text-body.typing::after { content: " \2588"; animation: blink 1s infinite; margin-left: 2px; }
@keyframes blink { 0% { opacity: 0; } 50% { opacity: 1; } 100% { opacity: 0; } }
.toolbar { margin-bottom: 8px; display: flex; align-items: center; }
.recording-hint { font-size: 12px; color: #f56c6c; margin-left: 10px; animation: blink 1s infinite; }
.history-list { height: 450px; overflow-y: auto; }
.history-item { padding: 12px; margin-bottom: 10px; border-radius: 6px; background: #f4f4f5; cursor: pointer; display: flex; justify-content: space-between; align-items: center; font-size: 14px; color: #606266; transition: all 0.3s; }
.history-item:hover { background: #e9e9eb; }
.history-item.active { background: #ecf5ff; color: #409eff; font-weight: bold; }
.delete-btn { color: #f56c6c; display: none; }
.history-item:hover .delete-btn { display: inline-block; }
.text-body p {
  margin: 0 0 10px 0;
}
.text-body p:last-child {
  margin-bottom: 0;
}
/* 代码块外框样式 */
.text-body pre {
  background-color: #f6f8fa;
  border-radius: 6px;
  padding: 12px;
  overflow-x: auto;
  margin: 10px 0;
  font-family: Consolas, Monaco, "Andale Mono", "Ubuntu Mono", monospace;
  font-size: 14px;
}

/* 行内代码样式 */
.text-body code {
  background-color: rgba(175, 184, 193, 0.2);
  padding: 2px 4px;
  border-radius: 4px;
  font-family: Consolas, Monaco, monospace;
  font-size: 13px;
  color: #c7254e;
}

/* 代码块内部的代码不要带行内代码的背景色 */
.text-body pre code {
  background-color: transparent;
  padding: 0;
  color: inherit;
}

/* 列表样式 */
.text-body ul, .text-body ol {
  padding-left: 20px;
  margin: 5px 0 10px 0;
}

/* 表格样式 */
.text-body table {
  border-collapse: collapse;
  width: 100%;
  margin: 10px 0;
}
.text-body th, .text-body td {
  border: 1px solid #dfe2e5;
  padding: 6px 13px;
}
.text-body tr:nth-child(2n) {
  background-color: #f6f8fa;
}

/* --- 驯服 Markdown 标题，防止文字突然变大 --- */
.text-body h1 { font-size: 18px; font-weight: bold; margin: 12px 0 8px 0; }
.text-body h2 { font-size: 17px; font-weight: bold; margin: 12px 0 8px 0; }
.text-body h3 { font-size: 16px; font-weight: bold; margin: 10px 0 8px 0; }
.text-body h4, .text-body h5, .text-body h6 { font-size: 15px; font-weight: bold; margin: 10px 0; }

/* 修正某些带底色的引言块样式 */
.text-body blockquote {
  margin: 10px 0;
  padding: 8px 15px;
  color: #666;
  background-color: #f8f9fa;
  border-left: 4px solid #d3dce6;
  border-radius: 4px;
}
</style>
