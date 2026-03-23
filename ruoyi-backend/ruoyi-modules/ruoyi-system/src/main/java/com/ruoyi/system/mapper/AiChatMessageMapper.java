package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.AiChatMessage;

public interface AiChatMessageMapper {
    public List<AiChatMessage> selectAiChatMessageList(AiChatMessage aiChatMessage);
    public int insertAiChatMessage(AiChatMessage aiChatMessage);
}