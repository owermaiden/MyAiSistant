package org.ower.MyAiSistant.dto;
public record UserDataRequest(
    String name,
    String details,
    String userPreferences,
    String contextData
) {}
