
package com.example.activity.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class JimengClient {



    private final String apiKey = "TW1Zd1pXRm1OREUxT1dNNE5HVmtPV0l3WWpnd05tSXhNVFl3TkdZd01qSQ==";
    private final String baseUrl = "https://visual.volcengineapi.com";

    public Flux<String> streamChat(List<Message> messages) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "jimeng-chat"); // 根据即梦文档调整
        requestBody.put("messages", messages);
        requestBody.put("stream", true);

        return WebClient.create()
                .post()
                .uri(baseUrl + "/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .map(this::parseJimengResponse);
    }

    private String parseJimengResponse(String chunk) {
        try {
            if (chunk.startsWith("data: ")) {
                String data = chunk.substring(6).trim();
                if ("[DONE]".equals(data)) {
                    return "[DONE]";
                }

                ObjectMapper mapper = new ObjectMapper();
                JsonNode node = mapper.readTree(data);

                // 解析即梦响应格式
                if (node.has("choices") && node.get("choices").size() > 0) {
                    JsonNode choice = node.get("choices").get(0);
                    if (choice.has("delta") && choice.get("delta").has("content")) {
                        return choice.get("delta").get("content").asText();
                    }
                }
            }
        } catch (Exception e) {
            log.debug("解析即梦响应失败: {}", chunk);
        }
        return "";
    }

    @Data
    public static class Message {
        private String role;
        private String content;
    }
}