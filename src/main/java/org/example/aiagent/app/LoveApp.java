package org.example.aiagent.app;

import org.example.aiagent.rag.LoveAppRagCustomAdvisorFactory;
import org.example.aiagent.rag.QueryRewriter;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.aiagent.advisor.MyLoggerAdvisor;
import org.example.aiagent.chatmemory.FileBasedSpringChatMemory;
import org.example.aiagent.demo.invoke.TestApiKey;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.chat.prompt.PromptTemplate;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Vector;

@Component
@Slf4j
public class LoveApp {
    @Resource(name = "pgVectorVectorStore")
    private VectorStore pgVectorStore;

    @Resource(name = "loveAppVectorStore")
    private VectorStore loveAppVectorStore;
    private final ChatClient chatClient;
    @Resource
    private QueryRewriter queryRewriter;

    public LoveApp(ChatModel dashscopeChatModel) {

        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
        ChatMemory chatMemory = new FileBasedSpringChatMemory(fileDir);

        MessageChatMemoryAdvisor memoryAdvisor =
                MessageChatMemoryAdvisor.builder(chatMemory).build();

        this.chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(TestApiKey.SYSTEM_PROMPT)
                .defaultAdvisors(
                        memoryAdvisor,
                        new MyLoggerAdvisor()
                )
                .build();
    }

    public String dochat(String message, String chatId) {

        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(
                        ChatMemory.CONVERSATION_ID,
                        chatId
                ))
                .call()
                .chatResponse();

        String content = chatResponse.getResult().getOutput().getText();

        log.info("content: {}", content);

        return content;
    }
    public Flux<String> doChatByStream(String message, String chatId) {
        return chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId)
                        .param(ChatMemory.CONVERSATION_ID, 10))
                .stream()
                .content();
    }
    record LoveReport(String title, List< String> suggestions) {
    }
    public LoveReport dochatWithReport(String message, String chatId) {

        LoveReport loveReport = chatClient.prompt()
                .system(TestApiKey.SYSTEM_PROMPT+"每次对话后都要生成恋爱结果，标题为{用户名}的恋爱报告，内容为建议列表")
                .user(message)
                .advisors(spec -> spec.param(
                        ChatMemory.CONVERSATION_ID,
                        chatId
                ))
                .call()
                .entity(LoveReport.class);
        log.info("loveReport: {}", loveReport);
        return loveReport;
    }
    public String doChatWithRag(String message, String chatId) {
        // 使用 Builder 模式创建 QuestionAnswerAdvisor
        QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor.builder(pgVectorStore)
                .build();
        String rewriteMessage = queryRewriter.doQueryRewrite( message);
        ChatResponse chatResponse = chatClient.prompt()
                .user(rewriteMessage)
                .advisors(spec -> spec.param(
                        ChatMemory.CONVERSATION_ID,
                        chatId
                ))
                .advisors(new MyLoggerAdvisor())
                .advisors(questionAnswerAdvisor)
//                .advisors(
//                        LoveAppRagCustomAdvisorFactory.createLoveAppRagCustomAdvisor(
//                                loveAppVectorStore,
//                                "单身"
//                        )
//                )
                .call()
                .chatResponse();

        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }
    @Resource
    private ToolCallback[] allTools;

    public String doChatWithTools(String message, String chatId) {
        ChatResponse response = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(
                        ChatMemory.CONVERSATION_ID,
                        chatId
                ))

                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(allTools)
                .call()
                .chatResponse();
        String content = response.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }
    @Resource
    private ToolCallbackProvider toolCallbackProvider;

    public String doChatWithMcp(String message, String chatId) {
        ChatResponse response = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(
                        ChatMemory.CONVERSATION_ID,
                        chatId
                ))
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(allTools)
                .call()
                .chatResponse();
        String content = response.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }


}