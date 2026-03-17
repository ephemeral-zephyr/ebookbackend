package com.itheima.backend.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    // 🌟 1. 填入你申请的 API Key
    private static final String API_KEY = "sk-f2af9a4f33254c089dfa7f42f71ea764";

    // 🌟 2. DeepSeek 的 API 地址 (如果你用其他模型，换成对应的 URL 即可)
    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";

    public String askAi(String prompt) {
        RestTemplate restTemplate = new RestTemplate();

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(API_KEY);

        // 组装请求体 (格式是 OpenAI 兼容的通用标准格式)
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "deepseek-chat"); // 使用的模型名字

        // 构造对话消息
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt); // 这里就是你要问 AI 的话
        messages.add(userMessage);

        requestBody.put("messages", messages);

        // 发送请求
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(API_URL, entity, Map.class);

            // 解析 AI 返回的结果并提取文字
            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    return (String) message.get("content");
                }
            }
            return "AI 没有返回内容，请稍后再试。";
        } catch (Exception e) {
            e.printStackTrace();
            return "AI 请求失败: " + e.getMessage();
        }
    }
}