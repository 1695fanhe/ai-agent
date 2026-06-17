package org.example.aiagent.demo.invoke;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SpringAIInvoke implements CommandLineRunner {
    @Resource
    private ChatClient chatClient;

    @Override
    public void run(String... args) throws Exception {
        String response = chatClient.prompt()
                .user("你是谁")
                .call()
                .content();
        System.out.println(response);
    }
}
