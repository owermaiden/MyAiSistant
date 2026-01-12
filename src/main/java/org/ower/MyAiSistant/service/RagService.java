package org.ower.MyAiSistant.service;

import dev.langchain4j.model.chat.ChatLanguageModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagService {

    private static final Logger logger = LoggerFactory.getLogger(RagService.class);

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    @Autowired
    private DocumentService documentService;

    @Value("${rag.enabled:true}")
    private boolean ragEnabled;

    /**
     * Generate a response using RAG pipeline
     * @param query User's question or input
     * @param additionalContext Additional context to include
     * @return AI-generated response
     */
    public String generateResponseWithRag(String query, String additionalContext) {
        logger.info("🔍 RAG Query: {}", query);
        StringBuilder contextBuilder = new StringBuilder();

        // Step 1: Retrieve relevant documents from vector store
        if (ragEnabled) {
            List<String> relevantDocs = documentService.searchRelevantDocuments(query);
            logger.info("📚 Retrieved {} relevant document segments", relevantDocs.size());

            if (!relevantDocs.isEmpty()) {
                contextBuilder.append("Relevant information from knowledge base:\n");
                for (int i = 0; i < relevantDocs.size(); i++) {
                    contextBuilder.append(i + 1).append(". ").append(relevantDocs.get(i)).append("\n");
                    logger.debug("   Segment {}: {}", i + 1, relevantDocs.get(i).substring(0, Math.min(100, relevantDocs.get(i).length())) + "...");
                }
                contextBuilder.append("\n");
            } else {
                logger.warn("⚠️ No relevant documents found for query: {}", query);
            }
        }

        // Step 2: Add additional context if provided
        if (additionalContext != null && !additionalContext.isEmpty()) {
            contextBuilder.append("Additional context:\n")
                    .append(additionalContext)
                    .append("\n\n");
        }

        // Step 3: Build the final prompt with context
        String prompt = buildPromptWithContext(query, contextBuilder.toString());

        // Step 4: Generate response using Ollama
        return chatLanguageModel.generate(prompt);
    }

    /**
     * Generate a simple response without RAG
     * @param query User's question or input
     * @return AI-generated response
     */
    public String generateSimpleResponse(String query) {
        return chatLanguageModel.generate(query);
    }

    /**
     * Build a prompt with retrieved context
     */
    private String buildPromptWithContext(String query, String context) {
        if (context.isEmpty()) {
            return query;
        }

        return String.format(
                """
                You are a helpful AI personal assistant with access to detailed information about the user.
                
                IMPORTANT: Use the following personal information from the knowledge base to provide personalized,
                context-aware responses. Reference specific details from the user's profile when relevant.
                
                %s
                
                User's question: %s
                
                Instructions:
                - Provide a personalized response based on the user's information above
                - Reference specific details (hobbies, preferences, routine, etc.) when answering
                - Be conversational and act like you know the user personally
                - If the information needed is not in the context, you can ask clarifying questions
                """,
                context,
                query
        );
    }
}

