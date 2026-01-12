package org.ower.MyAiSistant.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.chroma.ChromaEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class LangChain4jConfig {

    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${ollama.model.chat}")
    private String ollamaChatModel;

    @Value("${ollama.timeout}")
    private Duration ollamaTimeout;

    @Value("${chroma.base-url}")
    private String chromaBaseUrl;

    @Value("${chroma.collection.name}")
    private String chromaCollectionName;

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(ollamaChatModel)
                .timeout(ollamaTimeout)
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        // Using local all-MiniLM-L6-v2 model for embeddings (free and fast)
        return new AllMiniLmL6V2EmbeddingModel();
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        try {
            // Use a simpler approach - let Chroma auto-create the collection
            ChromaEmbeddingStore store = ChromaEmbeddingStore.builder()
                    .baseUrl(chromaBaseUrl)
                    .collectionName(chromaCollectionName)
                    .build();
            return store;
        } catch (Exception e) {
            System.err.println("WARNING: Failed to connect to Chroma at " + chromaBaseUrl);
            System.err.println("Error: " + e.getMessage());
            System.err.println("Creating fallback in-memory store. Documents will not persist!");
            // Return an in-memory store as fallback
            return new dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore<>();
        }
    }
}

