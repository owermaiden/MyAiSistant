package org.ower.MyAiSistant.dto;
public record RagRequest(
        String query,
        String additionalContext,
        Boolean useRag
) {}
