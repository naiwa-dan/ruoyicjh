package com.ruoyi.ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

/**
 * AI 对话服务：普通对话 + SSE 流式输出。
 */
@Service
public class AiChatService
{
    private final ChatClient chatClient;

    public AiChatService(ChatClient.Builder chatClientBuilder)
    {
        this.chatClient = chatClientBuilder
                .defaultSystem("你是若依微服务平台的 AI 助手。回答简洁、准确，使用中文；不确定时不编造事实。")
                .build();
    }

    /** 普通请求：一次性返回完整回答 */
    public String chat(String message)
    {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    /** 流式请求：逐段把模型输出通过 SSE 推给前端，结束时发 done 事件 */
    public void stream(String message, SseEmitter emitter)
    {
        chatClient.prompt()
                .user(message)
                .stream()
                .content()
                .subscribe(
                        chunk -> {
                            try
                            {
                                emitter.send(SseEmitter.event().name("answer").data(chunk));
                            }
                            catch (IOException e)
                            {
                                emitter.completeWithError(e);
                            }
                        },
                        error -> emitter.completeWithError(error),
                        () -> {
                            try
                            {
                                emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                                emitter.complete();
                            }
                            catch (IOException e)
                            {
                                emitter.completeWithError(e);
                            }
                        });
    }
}
