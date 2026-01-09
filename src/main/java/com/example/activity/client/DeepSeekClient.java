package com.example.activity.client;


//import com.fasterxml.jackson.databind.ObjectMapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.List;


/**
 * 手动实现 DeepSeek 客户端，无 Spring AI 依赖
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeepSeekClient {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    // 从配置文件读取 DeepSeek 配置
    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.base-url}")
    private String baseUrl;

    @Value("${deepseek.model}")
    private String model;

    @Value("${deepseek.temperature:0.7}")
    private float temperature;

    @Value("${deepseek.max-tokens:2000}")
    private int maxTokens;

    /**
     * 流式调用 DeepSeek API
     */
    public Flux<String> streamChat(List<Message> messages) {
        // 构建请求体
        ChatRequest request = new ChatRequest();
        request.setModel(model);
        request.setMessages(messages);
        request.setTemperature(temperature);
        request.setMaxTokens(maxTokens);
        request.setStream(true); // 开启流式响应

        // 发送 POST 请求，流式接收响应
        return webClient.post()
                .uri(baseUrl + "/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(BodyInserters.fromValue(request))
                .retrieve()
                .bodyToFlux(String.class) // 流式读取响应字符串
                .map(this::parseStreamResponse); // 解析 SSE 格式响应
    }

    /**
     * 解析 DeepSeek 流式响应（SSE 格式）
     */
    private String parseStreamResponse(String rawResponse) {
        if (rawResponse == null || rawResponse.trim().isEmpty()) {
            return "";
        }
        // 1. 移除所有可能的 "data:" 前缀（包含空格变种，如 "data:   "）
        String trimmed = rawResponse.trim();
        if (trimmed.startsWith("data:")) {
            // 从 "data:" 后面开始截取（保留内容部分）
            trimmed = trimmed.substring("data:".length()).trim();
        }
        // 2. 处理结束标记
        if (trimmed.equals("[DONE]")) {
            return "[DONE]";
        }
//        StreamResponse response = objectMapper.readValue(trimmed, StreamResponse.class);
//          if (response.getChoices() != null && !response.getChoices().isEmpty()) {
//              Delta delta = response.getChoices().get(0).getDelta();
//              return delta != null ? delta.getContent() : "";
//          }
//         3. 解析JSON获取内容
        try {
            StreamResponse response = objectMapper.readValue(trimmed, StreamResponse.class);
            if (response.getChoices() != null && !response.getChoices().isEmpty()) {
                Delta delta = response.getChoices().get(0).getDelta();
                return delta != null ? delta.getContent() : "";
            }
        } catch (JsonProcessingException e) {
            // 解析失败时输出错误日志，避免影响整体流程
            log.error("解析DeepSeek响应失败: {}", trimmed, e);
        }
        return "";
    }

    //
    // 请求/响应实体类（适配 DeepSeek API 格式）
    //
    @Data
    public static class Message {
        private String role; // user/assistant/system
        private String content;
    }

    @Data
    private static class ChatRequest {
        private String model;
        private List<Message> messages;
        private float temperature;
        private int maxTokens;
        private boolean stream = true;
    }

    @Data
    private static class StreamResponse {
        private List<StreamChoice> choices;
    }

    @Data
    private static class StreamChoice {
        private Delta delta;
    }

    @Data
    private static class Delta {
        private String content;
    }
}