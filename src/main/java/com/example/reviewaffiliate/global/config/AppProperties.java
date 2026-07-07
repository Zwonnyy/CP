package com.example.reviewaffiliate.global.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String siteUrl,
        Admin admin,
        Ai ai,
        OpenAi openai,
        Gemini gemini,
        Tistory tistory
) {
    public record Admin(String username, String password) {
    }

    public record Ai(String provider) {
        public String normalizedProvider() {
            return provider == null || provider.isBlank() ? "gemini" : provider.trim().toLowerCase();
        }
    }

    public record OpenAi(String apiKey, String model, String baseUrl) {
        public boolean enabled() {
            return apiKey != null && !apiKey.isBlank();
        }
    }

    public record Gemini(String apiKey, String model, String baseUrl) {
        public boolean enabled() {
            return apiKey != null && !apiKey.isBlank();
        }
    }

    public record Tistory(String blogUrl, String writeUrl) {
    }
}
