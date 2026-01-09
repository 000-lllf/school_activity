package com.example.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.activity.entity.Activity;
import com.example.activity.entity.SignUp;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SignUpService extends IService<SignUp> {
    void updateSignUpStatusById(Integer signUpId);
    List<SignUp> getAvailableSignUps();
    Integer selectSignupId(@Param("studentId") String studentId,
                           @Param("activityId") Integer activityId);
    void updateSignUpRigisterStatusById(Integer signupId);
//    SignUp getSignUpByStudentAndActivity(String studentId, Integer activityId);
    List<SignUp> getActivitySignUpList(Integer activityId, Integer organizerId);
}
