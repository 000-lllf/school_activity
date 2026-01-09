package com.example.activity.dto;


import lombok.Data;

@Data
public class ChatRequestDto {
    private String sessionId; // 会话ID（首次可为null）
    private String message;   // 用户消息
}