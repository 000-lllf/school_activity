package com.example.activity.config;

import com.example.activity.service.impl.CustomUserDetailsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@Slf4j  // 添加日志
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 授权配置
                .authorizeHttpRequests(auth -> auth
                        // 静态资源允许所有访问
                        .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()

                        // 公开访问的页面
                        .requestMatchers("/", "/login", "/register", "/captcha").permitAll()

                        // 管理员页面 - 只有ADMIN角色可以访问
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // 其他页面都需要登录（包括学生和管理员）
                        .anyRequest().authenticated()
                )

                // 登录配置
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler(new AuthenticationSuccessHandler() {
                            @Override
                            public void onAuthenticationSuccess(HttpServletRequest request,
                                                                HttpServletResponse response,
                                                                Authentication authentication) throws IOException, ServletException {
                                log.info("登录成功，用户: {}", authentication.getName());

                                // 所有用户都跳转到/main
                                response.sendRedirect("/main");
                            }
                        })
                        .failureHandler(new AuthenticationFailureHandler() {
                            @Override
                            public void onAuthenticationFailure(HttpServletRequest request,
                                                                HttpServletResponse response,
                                                                AuthenticationException exception) throws IOException, ServletException {
                                log.error("登录失败: {}", exception.getMessage());
                                response.sendRedirect("/login?error=true");
                            }
                        })
                        .permitAll()
                )

                // 登出配置
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                )

                // =========== 添加这里：允许iframe嵌入 ===========
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions
                                        .sameOrigin()  // 允许同源的iframe
                                // 或者使用 disable() 允许所有iframe（不安全）
                                // .disable()
                        )
                )

                // 认证提供者
                .authenticationProvider(authenticationProvider())

                // 禁用CSRF（开发环境方便测试）
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // 使用BCrypt加密算法
        return new BCryptPasswordEncoder();
    }
}