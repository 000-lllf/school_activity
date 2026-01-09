package com.example.activity.service.impl;

import com.example.activity.service.EmailCodeService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class EmailCodeServiceImpl implements EmailCodeService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    // 存储验证码信息，key: 邮箱, value: {验证码, 过期时间}
    private final Map<String, CodeInfo> codeStorage = new ConcurrentHashMap<>();

    // 存储发送时间，防止频繁发送
    private final Map<String, LocalDateTime> sendTimeStorage = new ConcurrentHashMap<>();

    // 验证码有效时间（分钟）
    private static final int CODE_EXPIRE_MINUTES = 5;

    // 重发间隔时间（秒）
    private static final int RESEND_INTERVAL_SECONDS = 60;

    private static class CodeInfo {
        String code;
        LocalDateTime expireTime;

        CodeInfo(String code, LocalDateTime expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }
    }

    public EmailCodeServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendCode(String email) {
        // 检查是否在重发间隔内
        LocalDateTime lastSendTime = sendTimeStorage.get(email);
        if (lastSendTime != null) {
            if (lastSendTime.plusSeconds(RESEND_INTERVAL_SECONDS).isAfter(LocalDateTime.now())) {
                long secondsLeft = RESEND_INTERVAL_SECONDS -
                        java.time.Duration.between(lastSendTime, LocalDateTime.now()).getSeconds();
                throw new RuntimeException("请等待 " + secondsLeft + " 秒后再发送验证码");
            }
        }

        // 生成6位数字验证码
        String code = generateCode();
        LocalDateTime expireTime = LocalDateTime.now().plusMinutes(CODE_EXPIRE_MINUTES);

        // 存储验证码
        codeStorage.put(email, new CodeInfo(code, expireTime));
        sendTimeStorage.put(email, LocalDateTime.now());

        // 发送邮件
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("校园活动管理系统 - 邮箱验证码");
            message.setText("【校园活动管理系统】\n\n" +
                    "您正在修改密码，验证码为：" + code + "\n" +
                    "验证码有效时间：" + CODE_EXPIRE_MINUTES + "分钟\n" +
                    "如非本人操作，请忽略此邮件。");

            mailSender.send(message);
            log.info("验证码发送成功，邮箱：{}，验证码：{}", email, code);
        } catch (Exception e) {
            log.error("发送验证码邮件失败", e);
            throw new RuntimeException("验证码发送失败，请检查邮箱是否正确");
        }
    }

    @Override
    public boolean verifyCode(String email, String code) {
        CodeInfo codeInfo = codeStorage.get(email);

        if (codeInfo == null) {
            log.warn("邮箱 {} 未发送验证码", email);
            return false;
        }

        if (codeInfo.expireTime.isBefore(LocalDateTime.now())) {
            log.warn("邮箱 {} 的验证码已过期", email);
            codeStorage.remove(email);
            return false;
        }

        boolean verified = codeInfo.code.equals(code);
        if (verified) {
            // 验证成功后移除验证码
            codeStorage.remove(email);
            sendTimeStorage.remove(email);
            log.info("邮箱 {} 验证码验证成功", email);
        } else {
            log.warn("邮箱 {} 验证码验证失败，输入：{}，正确：{}", email, code, codeInfo.code);
        }

        return verified;
    }

    @Override
    public boolean hasSentCode(String email) {
        CodeInfo codeInfo = codeStorage.get(email);
        return codeInfo != null && codeInfo.expireTime.isAfter(LocalDateTime.now());
    }

    private String generateCode() {
        Random random = new Random();
        // 生成6位数字验证码
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}
