package com.ruoyi.system.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.system.domain.BotLlmConfig;

/**
 * 大模型基础配置Service接口
 *
 * @author knowdee
 * @date 2024-10-23
 */
public interface IBotLlmConfigService
{
    /**
     * 查询大模型基础配置
     *
     * @param llmId 大模型基础配置主键
     * @return 大模型基础配置
     */
    public BotLlmConfig selectBotLlmConfigByLlmId(Long llmId);

    /**
     * 查询大模型基础配置列表
     *
     * @param botLlmConfig 大模型基础配置
     * @return 大模型基础配置集合
     */
    public List<BotLlmConfig> selectBotLlmConfigList(BotLlmConfig botLlmConfig);

    /**
     * 查询大模型基础配置分页列表
     *
     * @param botLlmConfig 大模型基础配置
     * @return 大模型基础配置集合
     */
    public List<BotLlmConfig> selectBotLlmConfigList(Page page, BotLlmConfig botLlmConfig);

    /**
     * 新增大模型基础配置
     *
     * @param botLlmConfig 大模型基础配置
     * @return 结果
     */
    public int insertBotLlmConfig(BotLlmConfig botLlmConfig);

    /**
     * 修改大模型基础配置
     *
     * @param botLlmConfig 大模型基础配置
     * @return 结果
     */
    public int updateBotLlmConfig(BotLlmConfig botLlmConfig);

    /**
     * 批量删除大模型基础配置
     *
     * @param llmIds 需要删除的大模型基础配置主键集合
     * @return 结果
     */
    public int deleteBotLlmConfigByLlmIds(Long[] llmIds);

    /**
     * 删除大模型基础配置信息
     *
     * @param llmId 大模型基础配置主键
     * @return 结果
     */
    public int deleteBotLlmConfigByLlmId(Long llmId);
}
