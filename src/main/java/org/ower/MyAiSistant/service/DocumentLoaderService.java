package org.ower.MyAiSistant.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * Service to automatically load and ingest documents from the /documents folder on startup
 */
@Service
public class DocumentLoaderService implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DocumentLoaderService.class);

    @Autowired
    private DocumentService documentService;

    @Override
    public void run(String... args) {
        logger.info("🚀 Starting automatic document ingestion...");

        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("file:documents/*.txt");

            if (resources.length == 0) {
                logger.warn("⚠️ No documents found in /documents folder");
                return;
            }

            int totalSegments = 0;
            int documentsLoaded = 0;

            for (Resource resource : resources) {
                try {
                    String filename = resource.getFilename();
                    logger.info("📄 Loading document: {}", filename);

                    // Read file content
                    String content;
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                        content = reader.lines().collect(Collectors.joining("\n"));
                    }

                    // Ingest the document with metadata
                    int segments = documentService.ingestDocument(content, filename);
                    totalSegments += segments;
                    documentsLoaded++;

                    logger.info("✅ Ingested {} (segments: {})", filename, segments);

                } catch (Exception e) {
                    logger.error("❌ Failed to load document: {}", resource.getFilename(), e);
                }
            }

            logger.info("🎉 Document ingestion complete!");
            logger.info("📊 Total documents loaded: {}", documentsLoaded);
            logger.info("📊 Total segments stored: {}", totalSegments);

        } catch (Exception e) {
            logger.error("❌ Failed to load documents from /documents folder", e);
        }
    }
}

