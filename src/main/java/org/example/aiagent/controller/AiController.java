package org.example.aiagent.controller;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.aiagent.agent.ManusAgent;
import org.example.aiagent.app.LoveApp;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private LoveApp loveApp;

    @Resource
    private ToolCallback[] allTools;

    @Resource
    private ChatModel dashscopeChatModel;

    // 按 chatId 缓存 ManusAgent 实例，保持对话上下文
    private final ConcurrentHashMap<String, ManusAgent> sessions = new ConcurrentHashMap<>();

    @GetMapping("/manus/chat")
    public SseEmitter doChatWithManus(String message, String chatId) {
        ManusAgent agent = sessions.computeIfAbsent(chatId, k -> new ManusAgent(allTools, dashscopeChatModel));
        SseEmitter emitter = agent.runStream(message);
        // 完成后重置状态，以便下次请求可以继续对话
        emitter.onCompletion(() -> {
            agent.resetState();
        });
        emitter.onTimeout(() -> {
            agent.resetState();
        });
        return emitter;
    }
}