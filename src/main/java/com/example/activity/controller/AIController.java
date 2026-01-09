package com.example.activity.controller;

import com.example.activity.client.DeepSeekClient;
import com.example.activity.dto.ChatRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;  // 改为 @Controller
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Controller  // 改为 @Controller
@RequestMapping("/chat")
@RequiredArgsConstructor
public class AIController {

    private final DeepSeekClient deepSeekClient;
    private final ConcurrentHashMap<String, List<DeepSeekClient.Message>> sessionHistory = new ConcurrentHashMap<>();

    /**
     * 返回聊天页面（用于iframe）
     */
    @GetMapping
    public String chatPage(Model model) {
        // 生成一个sessionId用于区分不同用户的对话
        String sessionId = UUID.randomUUID().toString();
        model.addAttribute("sessionId", sessionId);
        model.addAttribute("title", "校园助手");
        return "chat";  // 这会返回 templates/chat.html
    }

    /**
     * 流式对话接口
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ResponseBody
    public Flux<String> streamMessage(@RequestBody ChatRequestDto request) {
        String userMessage = request.getMessage().trim();
        if (userMessage.isEmpty()) {
            return Flux.just("data: 请输入有效消息\n\n");
        }

        String sessionId = request.getSessionId();
        List<DeepSeekClient.Message> messages = sessionHistory.computeIfAbsent(sessionId, k -> new CopyOnWriteArrayList<>());

        DeepSeekClient.Message userMsg = new DeepSeekClient.Message();
        userMsg.setRole("user");
        userMsg.setContent(userMessage);
        messages.add(userMsg);

        log.info("【DeepSeek】会话{}：用户提问：{}", sessionId, userMessage);

        return deepSeekClient.streamChat(messages)
                .map(content -> {
                    if ("[DONE]".equals(content)) {
                        return "data: [DONE]\n\n";
                    } else if (!content.isEmpty()) {
                        return "data: " + content + "\n\n";
                    }
                    return "";
                })
                .doOnComplete(() -> {
                    log.info("【DeepSeek】会话{}：流式对话结束", sessionId);
                })
                .doOnError(error -> {
                    log.error("【DeepSeek】会话{}：对话错误", sessionId, error);
                });
    }

    /**
     * 清空对话历史
     */
    @DeleteMapping("/history/clear")
    @ResponseBody
    public ResponseEntity<String> clearHistory(@RequestParam String sessionId) {
        sessionHistory.remove(sessionId);
        log.info("【DeepSeek】会话{}：历史已清空", sessionId);
        return ResponseEntity.ok("会话" + sessionId + "的历史已清空");
    }
}