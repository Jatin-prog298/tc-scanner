package com.example.tcscanner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Maps the gemini.* settings in application.properties into a typed object. */
@ConfigurationProperties(prefix = "gemini")
public record GeminiProperties(String apiKey, String model, String baseUrl) {}
