package com.ruoyi.ai.controller;

import com.ruoyi.ai.service.AiChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

/**
 * AI 对话接口（经网关访问：/ai/chat/...）
 */
@RestController
@RequestMapping("/chat")
public class AiChatController
{
    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService)
    {
        this.aiChatService = aiChatService;
    }

    /** 普通对话：POST /ai/chat/completions */
    @PostMapping("/completions")
    public Map<String, String> completions(@RequestBody ChatRequest request)
    {
        if (request == null || request.message() == null || request.message().isBlank())
        {
            throw new IllegalArgumentException("message 不能为空");
        }
        return Map.of("answer", aiChatService.chat(request.message()));
    }

    /** 流式对话：POST /ai/chat/stream（SSE，事件 answer / done） */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestBody ChatRequest request)
    {
        if (request == null || request.message() == null || request.message().isBlank())
        {
            throw new IllegalArgumentException("message 不能为空");
        }
        SseEmitter emitter = new SseEmitter(120_000L);
        aiChatService.stream(request.message(), emitter);
        return emitter;
    }

    public record ChatRequest(String message)
    {
    }
}
