package org.example.aiagent.rag;

import org.elasticsearch.client.RestClient;  // 注意是官方 client 包
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStoreOptions;
import org.springframework.ai.vectorstore.elasticsearch.SimilarityFunction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ElasticsearchVectorStoreConfig {

    @Bean
    public VectorStore pgVectorVectorStore(RestClient restClient,  // 直接注入 RestClient
                                           EmbeddingModel dashscopeEmbeddingModel) {
        ElasticsearchVectorStoreOptions options = new ElasticsearchVectorStoreOptions();
        options.setIndexName("ai-agent-vector-store");
        options.setDimensions(1024);
        options.setSimilarity(SimilarityFunction.cosine);  // 直接用枚举常量更简洁
        return ElasticsearchVectorStore.builder(restClient, dashscopeEmbeddingModel)
                .options(options)
                .initializeSchema(true)
                .build();
    }
}