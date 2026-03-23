package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 个人收藏对象 my_collection
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MyCollection extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 标题/任务名 */
    private String title;

    /** 分类 */
    private String category;

    /** 标签 */
    private String tags;

    /** 详细内容 */
    private String content;

    /** 优先级 (1:紧急, 2:高, 3:中, 4:低) */
    private Integer priority;

    /** 状态 (0:进行中, 1:已完成, 2:已存档) */
    private Integer status;

    /** 来源链接 */
    private String sourceUrl;

    /** 创建时间 (继承自BaseEntity，这里主要处理格式) */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}