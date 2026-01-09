// src/main/java/com/example/activity/service/ActivityService.java
package com.example.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.activity.entity.Activity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ActivityService extends IService<Activity> {

    /**
     * 创建活动
     */
    boolean createActivity(Activity activity, Integer organizerId);

    /**
     * 编辑活动（只能编辑待审核的活动）
     */
    boolean editActivity(Integer activityId, Activity activity, Integer organizerId);

    /**
     * 获取待审核活动列表
     */
    List<Activity> getPendingReviewActivities();

    /**
     * 审核活动
     * @param activityId 活动ID
     * @param reviewStatus 审核状态：1-通过，2-拒绝
     * @param rejectionReason 拒绝原因（可选）
     */
    boolean reviewActivity(Integer activityId, Integer reviewStatus, String rejectionReason);

    /**
     * 获取用户创建的活动列表
     */
    List<Activity> getUserActivities(Integer organizerId);

    /**
     * 获取用户创建的待审核活动
     */
    List<Activity> getUserPendingReviewActivities(Integer organizerId);

    /**
     * 活动列表（已审核）
     */
    List<Activity> getApprovedActivities();

    /**
     * 查询个人用户所有未取消报名的activity
     */
    List<Activity> getAvailableActivities(String studentId);

    /**
     * 所有已经审核完成的活动
     */
    List<Activity> selectReviewActivities();
    List<Activity> selectReviewActivitiesWithSearch(
            String activityName,
            String activityVenue,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    List<Map<String, Object>> getActivityCountByCategory();

    List<Activity> getAvailableActivities(
            String studentId,
            String activityName,
            String activityVenue,
            LocalDateTime startTime,
            LocalDateTime endTime
    );
}