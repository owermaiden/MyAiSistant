package org.ower.MyAiSistant.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    private static final Logger logger = LoggerFactory.getLogger(DocumentService.class);

    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Value("${rag.max-results:5}")
    private int maxResults;

    @Value("${rag.min-score:0.6}")
    private double minScore;

    /**
     * Ingest a document into the vector store
     * @param content The document content
     * @param metadata Additional metadata for the document
     * @return The number of segments stored
     */
    public int ingestDocument(String content, String metadata) {
        // Create a document
        Document document = Document.from(content);

        // Split the document into smaller segments (chunks)
        DocumentSplitter splitter = DocumentSplitters.recursive(
                300,  // max segment size in characters
                50    // max overlap between segments
        );

        List<TextSegment> segments = splitter.split(document);

        // Add metadata to segments
        if (metadata != null && !metadata.isEmpty()) {
            segments = segments.stream()
                    .map(segment -> TextSegment.from(
                            segment.text(),
                            segment.metadata().add("source", metadata)
                    ))
                    .collect(Collectors.toList());
        }

        // Generate embeddings and store them
        for (TextSegment segment : segments) {
            Embedding embedding = embeddingModel.embed(segment).content();
            embeddingStore.add(embedding, segment);
        }

        return segments.size();
    }

    /**
     * Search for relevant documents based on a query
     * @param query The search query
     * @return List of relevant text segments
     */
    public List<String> searchRelevantDocuments(String query) {
        logger.debug("🔍 Searching for documents matching: {}", query);

        // Generate embedding for the query
        Embedding queryEmbedding = embeddingModel.embed(query).content();

        // Search for relevant segments
        List<EmbeddingMatch<TextSegment>> relevantSegments =
                embeddingStore.findRelevant(queryEmbedding, maxResults, minScore);

        logger.info("📊 Found {} matches (maxResults: {}, minScore: {})",
                relevantSegments.size(), maxResults, minScore);

        for (int i = 0; i < relevantSegments.size(); i++) {
            EmbeddingMatch<TextSegment> match = relevantSegments.get(i);
            logger.debug("   Match {}: score={}, text={}",
                    i + 1,
                    match.score(),
                    match.embedded().text().substring(0, Math.min(80, match.embedded().text().length())) + "...");
        }

        // Extract and return the text content
        return relevantSegments.stream()
                .map(match -> match.embedded().text())
                .collect(Collectors.toList());
    }

    /**
     * Ingest multiple documents at once
     * @param documents List of document contents
     * @param metadata Common metadata for all documents
     * @return Total number of segments stored
     */
    public int ingestDocuments(List<String> documents, String metadata) {
        int totalSegments = 0;
        for (String doc : documents) {
            totalSegments += ingestDocument(doc, metadata);
        }
        return totalSegments;
    }
}

