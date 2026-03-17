package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping("/ask")
    public Result<String> askAiAssistant(@RequestBody Map<String, String> params) {
        // 前端传过来的问题，比如 "帮我翻译这句话: Apple"
        String text = params.get("text");
        String action = params.get("action"); // 比如 "explain" (解释), "translate" (翻译), "summarize" (总结)

        // 我们在后端偷偷给 AI 加上一句“系统提示词”，让它表现得像个专业的阅读助手
        String prompt = buildPrompt(action, text);

        // 调用刚才写的 Service
        String answer = aiService.askAi(prompt);
        return Result.success(answer);
    }

    // 组装 Prompt 提示词的私有方法
    private String buildPrompt(String action, String text) {
        if ("translate".equals(action)) {
            return "你是一个专业的文学翻译家。请帮我将以下划线文本翻译成流畅的中文（如果是中文则翻译成英文），只返回翻译结果，不要废话：\n\n" + text;
        } else if ("summarize".equals(action)) {
            return "你是一个阅读助手。请帮我用一句话精简地总结以下文本的核心意思：\n\n" + text;
        } else {
            // 默认是解释 (explain)
            return "你是一个渊博的学者。请帮我解释以下文本中的概念、生僻字或深层含义，语言要生动易懂，适合阅读时作为旁注：\n\n" + text;
        }
    }
}