package org.example.aiagent.rag;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.document.Document;

import java.util.List;

@Configuration
public class LoveAppVectorStoreConfig {

    @Resource
    private LoveAppDocumentLoader loveAppDocumentLoader;
    @Resource
    private MyTokenTextSplitter myTokenTextSplitter;
    @Resource
    private MyKeywordEnricher myKeywordEnricher;

    @Bean
    public VectorStore loveAppVectorStore(EmbeddingModel embeddingModel) {
        // 使用 Spring AI 提供的 SimpleVectorStore
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(embeddingModel).build();

        // 加载 Markdown 文档
        List<Document> documents = loveAppDocumentLoader.loadMarkdowns();
//        List<Document> splitdocuments = myTokenTextSplitter.splitCustomized(documents);
        List<Document> splitdocuments=myKeywordEnricher.enrich(documents);
        // 添加到向量存储
        simpleVectorStore.add(splitdocuments);

        return simpleVectorStore;
    }
}