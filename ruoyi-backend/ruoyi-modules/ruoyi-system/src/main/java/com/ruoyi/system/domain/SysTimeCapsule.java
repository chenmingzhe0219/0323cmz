package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 时光胶囊对象 sys_time_capsule
 */
public class SysTimeCapsule extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 胶囊ID */
    private Long capsuleId;

    /** 胶囊标题 */
    private String title;

    /** 胶囊内容 */
    private String content;

    /** 投递者 */
    private String sender;

    /** 解封时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date openTime;

    /** 是否阅后即焚（0否 1是） */
    private String isBurn;

    /** 状态（0待解封 1已开启 2已销毁） */
    private String status;

    /** 心情标签 */
    private String moodType;

    // --- 下面是 Get 和 Set 方法 (如果你的项目用了 Lombok，可以直接在类头上加 @Data 注解省略这些) ---

    public Long getCapsuleId() { return capsuleId; }
    public void setCapsuleId(Long capsuleId) { this.capsuleId = capsuleId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public Date getOpenTime() { return openTime; }
    public void setOpenTime(Date openTime) { this.openTime = openTime; }

    public String getIsBurn() { return isBurn; }
    public void setIsBurn(String isBurn) { this.isBurn = isBurn; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMoodType() { return moodType; }
    public void setMoodType(String moodType) { this.moodType = moodType; }
}