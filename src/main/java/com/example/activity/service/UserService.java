package com.example.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.activity.dto.AccountDeleteRequest;
import com.example.activity.dto.ProfileUpdateRequest;
import com.example.activity.dto.RegisterRequest;
import com.example.activity.entity.User;

import java.util.List;

public interface UserService extends IService<User> {
    /**
     * 用户注册
     */
    User register(RegisterRequest registerRequest);

    /**
     * 根据学号查找用户
     */
    User findByStudentId(String studentId);

    /**
     * 是否存在当前学号
     */
    boolean isStudentExist(String studentId);

    /**
     * 获取当前登录的用户
     */
    User getCurrentUser();

    /**
     * 更新个人信息
     */
    User updatePassword(ProfileUpdateRequest profileUpdateRequest);

    /**
     * 验证当前密码
     */
    boolean verifyCurrentPassword(String password);

    /**
     * 注销账号
     */
    void deleteAccount(AccountDeleteRequest accountDeleteRequest);

    /**
     * 更新邮箱
     */
    void updateEmail(String email);

    /**
     * 更新手机号
     */
    void updatePhone(String phone);

    /**
     * 更新学院和专业
     */
    void updateCollegeAndMajor(String college, String major);
    /**
     * 获取所有用户
     */
    List<User> getAllUsers();

    /**
     * 获取所有学生信息
     */
    List<User> getAllStudents();

    /**
     *重置密码
     */
    boolean resetPasswordByAdmin(String studentId, String newPassword);
    User getUserByStudentId(String studentId);
    /**
     * 根据studentId查询用户（包含完整信息）
     */
    User UserByStudentId(String studentId);
}
