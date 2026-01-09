package com.example.activity.dto;

import lombok.Data;

@Data
public class MainStatsDTO {
    private Integer totalActivities;      // 总活动数
    private Integer myParticipations;     // 我的参与数
    private Integer myCreatedActivities;  // 我创建的活动数
    private Integer pendingApproval;      // 待审核活动数（管理员）
    private Integer totalUsers;           // 总用户数（管理员）
}
