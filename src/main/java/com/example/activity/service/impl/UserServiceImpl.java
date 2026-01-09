package com.example.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.activity.dto.AccountDeleteRequest;
import com.example.activity.dto.ProfileUpdateRequest;
import com.example.activity.dto.RegisterRequest;
import com.example.activity.entity.User;
import com.example.activity.mapper.UserMapper;
import com.example.activity.service.EmailCodeService;
import com.example.activity.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailCodeService emailCodeService;

    @Override
    public User register(RegisterRequest registerRequest) {
        log.info("注册请求：学号={}，姓名={}",registerRequest.getStudentId(),registerRequest.getName());
        //检查学号是否存在
        if(isStudentExist(registerRequest.getStudentId())) {
            throw new RuntimeException("学号已存在");
        }
        //检查两次密码是否一致
        if(registerRequest.getConfirmPassword() != null && !registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            throw new RuntimeException("两次输入的密码不一致");
        }

        //创建新用户
        User user = new User();
        BeanUtils.copyProperties(registerRequest,user);
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole("STUDENT");
        user.setStatus(1);

        log.info("用户信息:");
        log.info("✅学号: {}", user.getStudentId());
        log.info("✅姓名: {}", user.getName());
        log.info("✅角色: {}", user.getRole());
        log.info("✅状态: {}", user.getStatus());

        // 保存用户
        int result = userMapper.insert(user);
        if (result > 0) {
            log.info(" ✅ 用户注册成功，用户ID: {}", user.getId());
        } else {
            log.error(" ❌ 用户注册失败，学号: {}", user.getStudentId());
            throw new RuntimeException("注册失败，请稍后重试");
        }
        return user;
    }

    @Override
    public User findByStudentId(String studentId) {
        log.info("查询用户: studentId={}", studentId);
        return userMapper.findByStudentId(studentId);
    }

    @Override
    public boolean isStudentExist(String studentId) {
        int count = userMapper.countByStudentId(studentId);
        log.info("检查学号是否存在: studentId={}, count={}", studentId, count);
        return userMapper.countByStudentId(studentId) > 0;
    }

    @Override
    public User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            String username = ((UserDetails) principal).getUsername();
            log.info("当前登录用户学号: {}", username);
            return findByStudentId(username);
        }
        return null;
    }

    @Override
    @Transactional  //表示这是一个事务方法，如果方法执行中出现异常，所有数据库操作会回滚
    public User updatePassword(ProfileUpdateRequest request) {
        User currentUser = getCurrentUser();

        //修改密码，应该先验证原密码
        if (StringUtils.hasText(request.getNewPassword())) {
            if (!StringUtils.hasText(request.getCurrentPassword())) {
                throw new RuntimeException("修改密码需要提供当前密码");
            }

            if (!passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPassword())) {
                throw new RuntimeException("当前密码不正确");
            }

            if (!StringUtils.hasText(request.getEmailCode())) {
                throw new RuntimeException("修改密码需要邮箱验证码");
            }

            String userEmail = StringUtils.hasText(request.getEmail()) ?
                    request.getEmail() : currentUser.getEmail();

            if (userEmail == null || userEmail.trim().isEmpty()) {
                throw new RuntimeException("请先设置邮箱地址");
            }

            // 验证邮箱验证码
            if (!emailCodeService.verifyCode(userEmail, request.getEmailCode())) {
                throw new RuntimeException("邮箱验证码错误或已过期");
            }


            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                throw new RuntimeException("两次输入的新密码不一致");
            }

            // 更新密码
            currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
            currentUser.setUpdatedTime(LocalDateTime.now());
            updateById(currentUser);
        }
        log.info("用户 {} 更新了密码", currentUser.getStudentId());
        return currentUser;
    }

    @Override
    public boolean verifyCurrentPassword(String password) {
        User currentUser = getCurrentUser();
        return passwordEncoder.matches(password, currentUser.getPassword());
    }

    @Override
    @Transactional
    public void deleteAccount(AccountDeleteRequest request) {
        User currentUser = getCurrentUser();

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), currentUser.getPassword())) {
            throw new RuntimeException("密码错误，无法注销账号");
        }
        log.info("用户 {} 注销账号", currentUser.getStudentId());

        // 软删除：设置状态为禁用
        currentUser.setStatus(0);
        currentUser.setUpdatedTime(LocalDateTime.now());
        updateById(currentUser);
    }

    @Override
    @Transactional
    public void updateEmail(String email) {
        User currentUser = getCurrentUser();

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, email)          // 条件1：邮箱等于传入的email
                .ne(User::getId, currentUser.getId()); // 条件2：用户ID不等于当前用户ID
        if (count(queryWrapper) > 0) {
            throw new RuntimeException("该邮箱已被其他用户使用");
        }

        currentUser.setEmail(email);
        currentUser.setUpdatedTime(LocalDateTime.now());
        updateById(currentUser);
    }

    @Override
    @Transactional
    public void updatePhone(String phone) {
        User currentUser = getCurrentUser();

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, phone)
                .ne(User::getId, currentUser.getId());
        if (count(queryWrapper) > 0) {
            throw new RuntimeException("该手机号已被其他用户使用");
        }

        currentUser.setPhone(phone);
        currentUser.setUpdatedTime(LocalDateTime.now());
        updateById(currentUser);
    }

    @Override
    @Transactional
    public void updateCollegeAndMajor(String college, String major) {
        User currentUser = getCurrentUser();

        if (StringUtils.hasText(college)) {
            currentUser.setCollege(college);
        }
        if (StringUtils.hasText(major)) {
            currentUser.setMajor(major);
        }

        currentUser.setUpdatedTime(LocalDateTime.now());
        updateById(currentUser);
        log.info("用户 {} 更新了学院专业信息，学院: {}，专业: {}",
                currentUser.getStudentId(), college, major);
    }

    /**
     * 获取所有用户（管理员用）
     */
    public List<User> getAllUsers() {
        return userMapper.selectAll();
    }

    @Override
    public List<User> getAllStudents() {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getRole, "STUDENT")
                .orderByDesc(User::getCreatedTime);
        return userMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional
    public boolean resetPasswordByAdmin(String studentId, String newPassword) {
        User student = userMapper.findByStudentId(studentId);
        if (student == null) {
            log.error("管理员重置密码失败：学生不存在，学号={}", studentId);
            return false;
        }

        // 加密新密码
        String encodedPassword = passwordEncoder.encode(newPassword);
        student.setPassword(encodedPassword);
        student.setUpdatedTime(LocalDateTime.now());

        int result = userMapper.updateById(student);
        if (result > 0) {
            log.info("管理员重置了学生 {} 的密码", studentId);
            return true;
        }

        return false;
    }
    @Override
    public User getUserByStudentId(String studentId) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);
        return getOne(queryWrapper);
    }

    @Override
    public User UserByStudentId(String studentId) {
        return userMapper.findByStudentId(studentId);
    }
}
