package com.example.activity.dto;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class UserAndActivity {
    //报名编号
    private Integer id;

    //报名状态
    private String signupStatus;

    //活动开始时间
    private LocalDateTime activityStartTime;

    //活动结束时间
    private LocalDateTime activityEndTime;
    //报名开始时间

    private LocalDateTime registrationStartTime;
    //报名结束时间

    private LocalDateTime registrationEndTime;

    //活动名称
    private String activityName;

    //活动地点
    private String activityVenue;

    //活动编号
    private String activityCode;
    //用户名
    private String name;
    //用户学号
    private String studentId;
    private Integer activityId;

    private Integer activityStatus;

}
