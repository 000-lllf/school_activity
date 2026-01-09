package com.example.activity.service;

public interface EmailCodeService {

    /**
     * 发送验证码到指定邮箱
     */
    void sendCode(String email);

    /**
     * 验证邮箱验证码
     */
    boolean verifyCode(String email, String code);

    /**
     * 检查是否发送过验证码
     */
    boolean hasSentCode(String email);
}
