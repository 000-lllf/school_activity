package com.example.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.activity.entity.Activity;
import com.example.activity.entity.SignUp;
import com.example.activity.mapper.ActivityMapper;
import com.example.activity.mapper.SignUpMapper;
import com.example.activity.service.SignUpService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SignUpServiceImpl extends ServiceImpl<SignUpMapper, SignUp> implements SignUpService {

    @Autowired SignUpMapper signUpMapper;
    @Autowired ActivityMapper activityMapper;

    //用户根据报名表id根据的状态，取消报名,不可见
    public void updateSignUpStatusById(Integer signUpId) {
        UpdateWrapper<SignUp> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", signUpId)  // 根据主键ID
                .set("record_status", "disabled");  // 设置新状态

        signUpMapper.update(null, updateWrapper);
    }
    //状态为cancel，正在被取消的状态
    public void updateSignUpRigisterStatusById(Integer signupId){
        UpdateWrapper<SignUp> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", signupId)  // 根据主键ID
                .set("signup_status", "cancel");  // 设置新状态

        signUpMapper.update(null, updateWrapper);
    }



    public Integer selectSignupId(@Param("studentId") String studentId,
                           @Param("activityId") Integer activityId){
        return signUpMapper.selectSignupId(studentId,activityId);
    }

//    public SignUp getSignUpByStudentAndActivity(String studentId, Integer activityId){
//        return signUpMapper.selectByStudentAndActivity(studentId,activityId);
//    };


    //返回所有报名状态为available报名记录表根据创建时间排序
    @Override
    public List<SignUp> getAvailableSignUps() {
        // 创建查询条件
        QueryWrapper<SignUp> queryWrapper = new QueryWrapper<>();

        // 设置查询条件：record_status = 'available'
        queryWrapper.eq("record_status", "available");
        // 可以添加排序（按创建时间倒序）
        queryWrapper.orderByDesc("create_time");
        // 执行查询
        return this.list(queryWrapper);
    }

    @Override
    public List<SignUp> getActivitySignUpList(Integer activityId, Integer organizerId) {
        // 1. 通过 activityMapper 验证活动所有权
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        // 2. 验证发起者权限
        if (!activity.getOrganizerId().equals(organizerId)) {
            throw new RuntimeException("没有权限查看该活动的报名名单");
        }

        // 3. 查询报名记录
        QueryWrapper<SignUp> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId)
                .eq("record_status", "available")
                .eq("signup_status","registered")
                .orderByDesc("created_time");

        return this.list(queryWrapper);
    }
}
