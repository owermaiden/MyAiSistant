package org.ower.MyAiSistant.dto;
import java.time.Instant;
public record RagResponse(
        String response,
        Boolean ragUsed,
        long timestamp
) {
    public RagResponse(String response, Boolean ragUsed) {
        this(response, ragUsed, Instant.now().toEpochMilli());
    }
}
