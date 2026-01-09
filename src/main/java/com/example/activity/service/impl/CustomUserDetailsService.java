package com.example.activity.service.impl;

import com.example.activity.entity.User;
import com.example.activity.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("username = {} 开始加载",username);

        User user = userMapper.findByStudentId(username);
        log.info("数据库查询：{}",user != null ? "用户存在" : "用户不存在");
        if (user == null) {
            log.error("❗❗❗❗❗用户不存在: {}", username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        log.info("用户状态检查: status = {}", user.getStatus());
        if (user.getStatus() == 0) {
            log.error("❗❗❗❗❗账户已被禁用: {}", username);
            throw new UsernameNotFoundException("账户已被禁用");
        }

        log.info("用户详细信息:");
        log.info("  - 学号: {}", user.getStudentId());
        log.info("  - 姓名: {}", user.getName());
        log.info("  - 角色: {}", user.getRole());
        log.info("  - 状态: {}", user.getStatus());

        List<GrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + user.getRole())
        );

        log.info("✅ 用户加载成功: {}", username);
        return new org.springframework.security.core.userdetails.User(
                user.getStudentId(),
                user.getPassword(),
                authorities
        );
    }
}
