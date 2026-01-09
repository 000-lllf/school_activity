package com.example.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.activity.entity.SignUp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SignUpMapper extends BaseMapper<SignUp> {

    @Select("SELECT id FROM signup WHERE student_id = #{studentId} AND activity_id = #{activityId}")
    Integer selectSignupId(@Param("studentId") String studentId,
                           @Param("activityId") Integer activityId);

    @Update("""
        UPDATE signup s 
        JOIN activities a ON s.activity_id = a.activity_id 
        SET s.record_status = 'disabled', 
            s.updated_time = NOW() 
        WHERE a.registration_end_time < NOW()  -- 活动已结束
          AND s.record_status = 'available'  -- 当前还能取消
          AND s.signup_status = 'registered'  -- 用户已报名（未取消）
        """)
    int updateCancelStatusForExpiredActivities();


}

