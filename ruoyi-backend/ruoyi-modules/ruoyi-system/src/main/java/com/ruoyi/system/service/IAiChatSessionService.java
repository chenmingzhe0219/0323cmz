package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.AiChatSession;

public interface IAiChatSessionService {
    public AiChatSession selectAiChatSessionById(Long sessionId);
    public List<AiChatSession> selectAiChatSessionList(AiChatSession aiChatSession);
    public int insertAiChatSession(AiChatSession aiChatSession);
    public int updateAiChatSession(AiChatSession aiChatSession);
    public int deleteAiChatSessionBySessionId(Long sessionId);
}