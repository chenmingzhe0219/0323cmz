package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.AiChatSessionMapper;
import com.ruoyi.system.domain.AiChatSession;
import com.ruoyi.system.service.IAiChatSessionService;

@Service
public class AiChatSessionServiceImpl implements IAiChatSessionService {

    @Autowired
    private AiChatSessionMapper aiChatSessionMapper;

    @Override
    public AiChatSession selectAiChatSessionById(Long sessionId) {
        return aiChatSessionMapper.selectAiChatSessionById(sessionId);
    }

    @Override
    public List<AiChatSession> selectAiChatSessionList(AiChatSession aiChatSession) {
        return aiChatSessionMapper.selectAiChatSessionList(aiChatSession);
    }

    @Override
    public int insertAiChatSession(AiChatSession aiChatSession) {
        aiChatSession.setCreateTime(DateUtils.getNowDate());
        return aiChatSessionMapper.insertAiChatSession(aiChatSession);
    }

    @Override
    public int updateAiChatSession(AiChatSession aiChatSession) {
        aiChatSession.setUpdateTime(DateUtils.getNowDate());
        return aiChatSessionMapper.updateAiChatSession(aiChatSession);
    }

    @Override
    public int deleteAiChatSessionBySessionId(Long sessionId) {
        return aiChatSessionMapper.deleteAiChatSessionById(sessionId);
    }
}