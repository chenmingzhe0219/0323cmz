package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.AiChatMessage;

public interface IAiChatMessageService {
    public List<AiChatMessage> selectAiChatMessageList(AiChatMessage aiChatMessage);
    public int insertAiChatMessage(AiChatMessage aiChatMessage);
}