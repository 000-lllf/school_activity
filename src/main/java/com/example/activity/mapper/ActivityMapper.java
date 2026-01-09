package com.example.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.activity.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {

    /**
     * 查询待审核的活动列表
     */
    @Select("SELECT * FROM activities WHERE review_status = 0 ORDER BY created_time DESC")
    List<Activity> selectPendingReviewActivities();

    /**
     * 查询指定用户创建的活动
     */
    @Select("SELECT * FROM activities WHERE organizer_id = #{organizerId} ORDER BY created_time DESC")
    List<Activity> selectActivitiesByOrganizer(@Param("organizerId") Integer organizerId);

    /**
     * 查询指定用户创建的待审核活动
     */
    @Select("SELECT * FROM activities WHERE organizer_id = #{organizerId} AND review_status = 0 ORDER BY created_time DESC")
    List<Activity> selectPendingReviewByOrganizer(@Param("organizerId") Integer organizerId);

    /**
     * 查询已审核的活动列表
     */
    @Select("SELECT * FROM activities WHERE review_status = 1 ORDER BY created_time DESC")
    List<Activity> selectReviewActivities();
}