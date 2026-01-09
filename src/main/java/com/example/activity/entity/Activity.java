// src/main/java/com/example/activity/entity/Activity.java
package com.example.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("activities")
public class Activity {

    @TableId(value = "activity_id", type = IdType.AUTO)
    private Integer activityId;

    private String activityName;

    private String activityCode;

    private String activityVenue;

    private Integer organizerId;

    private String activityInfo;

    private LocalDateTime activityStartTime;

    private LocalDateTime activityEndTime;

    private LocalDateTime registrationStartTime;

    private LocalDateTime registrationEndTime;

    /**
     * 审核状态：0-待审核，1-审核通过,2-审核未通过
     */
    private Integer reviewStatus;

    /**
     * 活动状态：1-未开始，2-报名中，3-报名已结束,4-活动中，5-已结束
     */
    private Integer activityStatus;

    private Integer maxParticipants;

    private Integer currentParticipants;

    private String activityCategory;

    private String rejectionReason;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
}