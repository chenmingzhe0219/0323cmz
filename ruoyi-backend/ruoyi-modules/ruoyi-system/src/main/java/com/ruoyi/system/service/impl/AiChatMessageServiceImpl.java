package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.AiChatMessageMapper;
import com.ruoyi.system.domain.AiChatMessage;
import com.ruoyi.system.service.IAiChatMessageService;

@Service
public class AiChatMessageServiceImpl implements IAiChatMessageService {

    @Autowired
    private AiChatMessageMapper aiChatMessageMapper;

    @Override
    public List<AiChatMessage> selectAiChatMessageList(AiChatMessage aiChatMessage) {
        return aiChatMessageMapper.selectAiChatMessageList(aiChatMessage);
    }

    @Override
    public int insertAiChatMessage(AiChatMessage aiChatMessage) {
        aiChatMessage.setCreateTime(DateUtils.getNowDate());
        return aiChatMessageMapper.insertAiChatMessage(aiChatMessage);
    }
}