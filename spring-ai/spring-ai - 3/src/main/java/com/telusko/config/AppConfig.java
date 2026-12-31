package com.telusko.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig
{

    // We started with the Simple Vector Store
    // For that we are adding a dependency - spring-ai-advisors-vector-store
    @Bean
    public VectorStore vectorStore(EmbeddingModel model)
    {
        return SimpleVectorStore.builder(model).build();
    }

}
