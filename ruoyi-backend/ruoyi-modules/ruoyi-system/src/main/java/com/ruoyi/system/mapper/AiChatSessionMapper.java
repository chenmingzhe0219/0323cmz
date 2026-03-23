package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.AiChatSession;

public interface AiChatSessionMapper {
    public AiChatSession selectAiChatSessionById(Long sessionId);
    public List<AiChatSession> selectAiChatSessionList(AiChatSession aiChatSession);
    public int insertAiChatSession(AiChatSession aiChatSession);
    public int updateAiChatSession(AiChatSession aiChatSession);
    public int deleteAiChatSessionById(Long sessionId);
}