// src/main/java/com/example/activity/service/impl/ActivityServiceImpl.java
package com.example.activity.service.impl;
//import org.springframework.util.StringUtils;  // Spring的StringUtils

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.activity.entity.Activity;
import com.example.activity.entity.SignUp;
import com.example.activity.mapper.ActivityMapper;
import com.example.activity.mapper.SignUpMapper;
import com.example.activity.service.ActivityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private SignUpMapper signUpMapper;

    @Scheduled(fixedRate = 300000) // 5分钟 = 300000毫秒
    @Transactional
    public void updateAllActivitiesStatus() {
        List<Activity> activities = list();
        for (Activity activity : activities) {
            updateActivityStatus(activity);
        }
        updateBatchById(activities);
        log.info("已更新 {} 个活动的状态", activities.size());
    }


    @Override
    @Transactional
    public boolean createActivity(Activity activity, Integer organizerId) {
        activity.setOrganizerId(organizerId);
        activity.setReviewStatus(0); // 默认为待审核
        activity.setActivityStatus(1); // 默认为未开始
        activity.setCurrentParticipants(0); // 初始化为0

        // 检查活动编码是否唯一
        QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_code", activity.getActivityCode());
        Activity existActivity = getOne(queryWrapper);
        if (existActivity != null) {
            throw new RuntimeException("活动编码已存在");
        }

        // 验证时间逻辑
        validateActivityTime(activity);

        // 自动设置活动状态
        updateActivityStatus(activity);

        return save(activity);
    }

    @Override
    @Transactional
    public boolean editActivity(Integer activityId, Activity activity, Integer organizerId) {
        Activity existActivity = getById(activityId);

        if (existActivity == null) {
            throw new RuntimeException("活动不存在");
        }

        // 只能编辑自己创建的活动
        if (!existActivity.getOrganizerId().equals(organizerId)) {
            throw new RuntimeException("没有权限编辑该活动");
        }

        // 只能编辑待审核的活动
        if (existActivity.getReviewStatus() != 0) {
            throw new RuntimeException("只能编辑待审核的活动");
        }

        // 更新字段（保持原有的一些字段不变）
        existActivity.setActivityName(activity.getActivityName());
        existActivity.setActivityVenue(activity.getActivityVenue());
        existActivity.setActivityInfo(activity.getActivityInfo());
        existActivity.setActivityStartTime(activity.getActivityStartTime());
        existActivity.setActivityEndTime(activity.getActivityEndTime());
        existActivity.setRegistrationStartTime(activity.getRegistrationStartTime());
        existActivity.setRegistrationEndTime(activity.getRegistrationEndTime());
        existActivity.setMaxParticipants(activity.getMaxParticipants());
        existActivity.setActivityCategory(activity.getActivityCategory());

        // 验证时间逻辑
        validateActivityTime(existActivity);

        // 重新计算活动状态
        updateActivityStatus(existActivity);

        return updateById(existActivity);
    }

    @Override
    public List<Activity> getPendingReviewActivities() {
        return activityMapper.selectPendingReviewActivities();
    }

    @Override
    @Transactional
    public boolean reviewActivity(Integer activityId, Integer reviewStatus, String rejectionReason) {
        Activity activity = getById(activityId);

        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        if (activity.getReviewStatus() != 0) {
            throw new RuntimeException("该活动已审核");
        }

        activity.setReviewStatus(reviewStatus);

        if (reviewStatus == 2) {
            // 审核拒绝
            activity.setRejectionReason(rejectionReason);
        } else {
            // 审核通过
            activity.setRejectionReason(null);
        }

        // 更新活动状态
        updateActivityStatus(activity);

        return updateById(activity);
    }

    @Override
    public List<Activity> getUserActivities(Integer organizerId) {
        return activityMapper.selectActivitiesByOrganizer(organizerId);
    }

    @Override
    public List<Activity> getUserPendingReviewActivities(Integer organizerId) {
        return activityMapper.selectPendingReviewByOrganizer(organizerId);
    }

    /**
     * 验证活动时间逻辑
     */
    private void validateActivityTime(Activity activity) {
        LocalDateTime now = LocalDateTime.now();

        // 报名开始时间不能晚于报名结束时间
        if (activity.getRegistrationStartTime().isAfter(activity.getRegistrationEndTime())) {
            throw new RuntimeException("报名开始时间不能晚于报名结束时间");
        }

        // 活动开始时间不能晚于活动结束时间
        if (activity.getActivityStartTime().isAfter(activity.getActivityEndTime())) {
            throw new RuntimeException("活动开始时间不能晚于活动结束时间");
        }

        // 报名结束时间不能晚于活动开始时间
        if (activity.getRegistrationEndTime().isAfter(activity.getActivityStartTime())) {
            throw new RuntimeException("报名结束时间不能晚于活动开始时间");
        }

        // 报名开始时间不能早于当前时间（可选验证）
        if (activity.getRegistrationStartTime().isBefore(now)) {
            // 可以警告，但不阻止
            System.out.println("警告：报名开始时间早于当前时间");
        }
    }

    /**
     * 更新活动状态
     */
    private void updateActivityStatus(Activity activity) {
        LocalDateTime now = LocalDateTime.now();

        // 1-未开始，2-报名中，3-报名已结束,4-活动中，5-已结束
        if (now.isBefore(activity.getRegistrationStartTime())) {
            activity.setActivityStatus(1); // 未开始
        } else if (!now.isBefore(activity.getRegistrationStartTime()) &&
                !now.isAfter(activity.getRegistrationEndTime())) {
            activity.setActivityStatus(2); // 报名中
        } else if (now.isAfter(activity.getRegistrationEndTime()) &&
                now.isBefore(activity.getActivityStartTime())) {
            activity.setActivityStatus(3); // 报名已结束
        } else if (!now.isBefore(activity.getActivityStartTime()) &&
                !now.isAfter(activity.getActivityEndTime())) {
            activity.setActivityStatus(4); // 活动中
        } else if (now.isAfter(activity.getActivityEndTime())) {
            activity.setActivityStatus(5); // 已结束
        } else {
            activity.setActivityStatus(1); // 默认未开始
        }
    }
    /**
     * 活动列表
     */
    @Override
    public List<Activity> getApprovedActivities() {
        QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("review_status", 1)  // 审核通过
                .orderByDesc("created_time");  // 按创建时间倒序
        return list(queryWrapper);
    }

    @Override
    public List<Activity> getAvailableActivities(String studentId) {
        // 1. 先查询所有有available报名的活动ID
        QueryWrapper<SignUp> signUpQuery = new QueryWrapper<>();
        signUpQuery.select("DISTINCT activity_id")  // 去重查询活动ID
                //record_status状态为可见的
                .eq("record_status", "available")
                .eq("student_id", studentId);  // 根据用户ID筛选

        List<Object> activityIdList = signUpMapper.selectObjs(signUpQuery);

        // 如果没有数据，返回空列表
        if (activityIdList == null || activityIdList.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 根据活动ID查询活动详情
        QueryWrapper<Activity> activityQuery = new QueryWrapper<>();
        activityQuery.in("activity_id", activityIdList)
                .orderByDesc("created_time");

        return this.list(activityQuery);
    }

    @Override
    public List<Activity> selectReviewActivities() {
        return activityMapper.selectReviewActivities();
    }

    @Override
    public List<Map<String, Object>> getActivityCountByCategory() {
        QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("activity_category as category", "COUNT(*) as count")
                .groupBy("activity_category")
                .orderByDesc("count");

        return baseMapper.selectMaps(queryWrapper);
    }





    @Override
    public List<Activity> selectReviewActivitiesWithSearch(
            String activityName,
            String activityVenue,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        LambdaQueryWrapper<Activity> queryWrapper = new LambdaQueryWrapper<>();

        // 基础条件：审核通过（review_status = 1）
        queryWrapper.eq(Activity::getReviewStatus, 1);

        // 按活动名称模糊搜索
        if (StringUtils.isNotBlank(activityName)) {
            queryWrapper.like(Activity::getActivityName, activityName);
        }

        // 按活动地点模糊搜索
        if (StringUtils.isNotBlank(activityVenue)) {
            queryWrapper.like(Activity::getActivityVenue, activityVenue);
        }

        // 按时间范围搜索（开始时间在指定范围内）
        if (startTime != null && endTime != null) {
            queryWrapper.between(Activity::getActivityStartTime, startTime, endTime);
        } else if (startTime != null) {
            queryWrapper.ge(Activity::getActivityStartTime, startTime);
        } else if (endTime != null) {
            queryWrapper.le(Activity::getActivityStartTime, endTime);
        }

        // 按活动开始时间排序
        queryWrapper.orderByAsc(Activity::getActivityStartTime);

        return this.list(queryWrapper);
    }
//    @Override
//    public List<Activity> getAvailableActivities(String studentId) {
//        return getAvailableActivities(studentId, null, null, null, null);
//    }

    @Override
    public List<Activity> getAvailableActivities(
            String studentId,
            String activityName,
            String activityVenue,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        // 构建查询条件
        QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();

        // 基础条件：用户已报名且未取消
        queryWrapper.inSql("activity_id",
                "SELECT activity_id FROM signup " +
                        "WHERE student_id = '" + studentId + "' " +
                        "AND signup_status = 'registered' " +
                        "AND record_status = 'available'");

        // 添加条件筛选
//        if (StringUtils.hasText(activityName)) {
//            queryWrapper.like("activity_name", activityName);
//        }
//
//        if (StringUtils.hasText(activityVenue)) {
//            queryWrapper.like("activity_venue", activityVenue);
//        }
        // 使用Java原生判断
        if (activityName != null && !activityName.trim().isEmpty()) {
            queryWrapper.like("activity_name", activityName);
        }

        if (activityVenue != null && !activityVenue.trim().isEmpty()) {
            queryWrapper.like("activity_venue", activityVenue);
        }

        if (startTime != null) {
            queryWrapper.ge("activity_start_time", startTime);
        }

        if (endTime != null) {
            queryWrapper.le("activity_end_time", endTime);
        }

        // 按时间排序
        queryWrapper.orderByAsc("activity_start_time");

        return this.list(queryWrapper);
    }
}