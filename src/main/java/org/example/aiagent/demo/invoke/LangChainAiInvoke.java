package org.example.aiagent.demo.invoke;

import dev.langchain4j.model.openai.OpenAiChatModel;

public class LangChainAiInvoke {

    public static void main(String[] args) {

        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(TestApiKey.API_KEY)
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .modelName("qwen-plus")
                .build();

        String response = model.chat("你是谁");

        System.out.println(response);
    }
}