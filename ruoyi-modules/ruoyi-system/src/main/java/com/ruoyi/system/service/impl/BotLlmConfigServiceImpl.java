package com.ruoyi.system.service.impl;

import java.util.List;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ruoyi.common.core.utils.DateUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.BotLlmConfigMapper;
import com.ruoyi.system.domain.BotLlmConfig;
import com.ruoyi.system.service.IBotLlmConfigService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 大模型基础配置Service业务层处理
 *
 * @author knowdee
 * @date 2024-10-23
 */
@DS("slave")
@Service
public class BotLlmConfigServiceImpl implements IBotLlmConfigService
{
    @Resource
    private BotLlmConfigMapper botLlmConfigMapper;

    /**
     * 查询大模型基础配置
     *
     * @param llmId 大模型基础配置主键
     * @return 大模型基础配置
     */
    @Override
    public BotLlmConfig selectBotLlmConfigByLlmId(Long llmId)
    {
        return botLlmConfigMapper.selectBotLlmConfigByLlmId(llmId);
    }

    /**
     * 查询大模型基础配置列表
     *
     * @param botLlmConfig 大模型基础配置
     * @return 大模型基础配置
     */
    @Override
    public List<BotLlmConfig> selectBotLlmConfigList(BotLlmConfig botLlmConfig)
    {
        return botLlmConfigMapper.selectBotLlmConfigList(botLlmConfig);
    }

    /**
     * 查询大模型基础配置分页列表
     *
     * @param botLlmConfig 大模型基础配置
     * @return 大模型基础配置
     */
    @Override
    public List<BotLlmConfig> selectBotLlmConfigList(Page page, BotLlmConfig botLlmConfig)
    {
        return botLlmConfigMapper.selectBotLlmConfigList(page, botLlmConfig);
    }

    /**
     * 新增大模型基础配置
     *
     * @param botLlmConfig 大模型基础配置
     * @return 结果
     */
    @Override
    public int insertBotLlmConfig(BotLlmConfig botLlmConfig)
    {
        botLlmConfig.setCreateTime(DateUtils.getNowDate());
        return botLlmConfigMapper.insertBotLlmConfig(botLlmConfig);
    }

    /**
     * 修改大模型基础配置
     *
     * @param botLlmConfig 大模型基础配置
     * @return 结果
     */
    @Override
    public int updateBotLlmConfig(BotLlmConfig botLlmConfig)
    {
        botLlmConfig.setUpdateTime(DateUtils.getNowDate());
        return botLlmConfigMapper.updateBotLlmConfig(botLlmConfig);
    }

    /**
     * 批量删除大模型基础配置
     *
     * @param llmIds 需要删除的大模型基础配置主键
     * @return 结果
     */
    @Override
    public int deleteBotLlmConfigByLlmIds(Long[] llmIds)
    {
        return botLlmConfigMapper.deleteBotLlmConfigByLlmIds(llmIds);
    }

    /**
     * 删除大模型基础配置信息
     *
     * @param llmId 大模型基础配置主键
     * @return 结果
     */
    @Override
    public int deleteBotLlmConfigByLlmId(Long llmId)
    {
        return botLlmConfigMapper.deleteBotLlmConfigByLlmId(llmId);
    }
}
