package org.ower.MyAiSistant.controller;

import org.ower.MyAiSistant.dto.*;
import org.ower.MyAiSistant.service.DocumentService;
import org.ower.MyAiSistant.service.RagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rag")
@CrossOrigin(origins = "*")
public class RagController {

    @Autowired
    private RagService ragService;

    @Autowired
    private DocumentService documentService;

    /**
     * Ingest a document into the vector store
     */
    @PostMapping("/ingest")
    public ResponseEntity<DocumentIngestResponse> ingestDocument(@RequestBody DocumentIngestRequest request) {
        try {
            int segmentsStored = documentService.ingestDocument(
                    request.content(),
                    request.metadata()
            );

            return ResponseEntity.ok(new DocumentIngestResponse(
                    segmentsStored,
                    "Document successfully ingested into vector store"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new DocumentIngestResponse(
                            0,
                            "Failed to ingest document: " + e.getMessage()
                    ));
        }
    }

    /**
     * Ingest multiple documents at once
     */
    @PostMapping("/ingest/batch")
    public ResponseEntity<DocumentIngestResponse> ingestDocuments(@RequestBody List<DocumentIngestRequest> requests) {
        try {
            int totalSegments = 0;
            for (DocumentIngestRequest request : requests) {
                totalSegments += documentService.ingestDocument(
                        request.content(),
                        request.metadata()
                );
            }

            return ResponseEntity.ok(new DocumentIngestResponse(
                    totalSegments,
                    "Successfully ingested " + requests.size() + " documents"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new DocumentIngestResponse(
                            0,
                            "Failed to ingest documents: " + e.getMessage()
                    ));
        }
    }

    /**
     * Search for relevant documents
     */
    @PostMapping("/search")
    public ResponseEntity<List<String>> searchDocuments(@RequestBody String query) {
        try {
            List<String> results = documentService.searchRelevantDocuments(query);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Generate a response using RAG pipeline
     */
    @PostMapping("/chat")
    public ResponseEntity<RagResponse> chatWithRag(@RequestBody RagRequest request) {
        try {
            boolean useRag = request.useRag() != null ? request.useRag() : true;
            String response;

            if (useRag) {
                response = ragService.generateResponseWithRag(
                        request.query(),
                        request.additionalContext()
                );
            } else {
                response = ragService.generateSimpleResponse(request.query());
            }

            return ResponseEntity.ok(new RagResponse(response, useRag));
        } catch (Exception e) {
            return ResponseEntity.ok(new RagResponse(
                    "Error generating response: " + e.getMessage(),
                    false
            ));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("RAG service is healthy");
    }
}

