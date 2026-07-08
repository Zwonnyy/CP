package com.example.reviewaffiliate.ai.service;

import com.example.reviewaffiliate.ai.dto.ReviewDraftRequest;
import com.example.reviewaffiliate.ai.dto.ReviewDraftResult;
import com.example.reviewaffiliate.global.config.AppProperties;
import com.example.reviewaffiliate.product.domain.Product;
import com.example.reviewaffiliate.product.service.ProductService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.Duration;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class ReviewDraftAiService {

    private static final Pattern NON_SLUG_CHARS = Pattern.compile("[^a-z0-9]+");

    private final ProductService productService;
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public ReviewDraftAiService(
            ProductService productService,
            AppProperties appProperties,
            ObjectMapper objectMapper
    ) {
        this.productService = productService;
        this.appProperties = appProperties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public boolean enabled() {
        return switch (provider()) {
            case "openai" -> appProperties.openai() != null && appProperties.openai().enabled();
            case "gemini" -> appProperties.gemini() != null && appProperties.gemini().enabled();
            default -> false;
        };
    }

    public String provider() {
        return appProperties.ai() == null ? "gemini" : appProperties.ai().normalizedProvider();
    }

    public ReviewDraftResult generate(ReviewDraftRequest request) {
        if (!enabled()) {
            throw new IllegalStateException(requiredApiKeyMessage());
        }

        Product product = productService.getWithCategoryById(request.productId());
        String prompt = buildPrompt(request, product);
        String outputText = switch (provider()) {
            case "openai" -> callOpenAiResponsesApi(prompt);
            case "gemini" -> callGeminiInteractionsApi(prompt);
            default -> throw new IllegalStateException("Unsupported AI provider: " + provider());
        };
        ReviewDraftResult result = parseDraft(outputText);

        return new ReviewDraftResult(
                fallback(result.title(), product.getName() + " review"),
                fallback(result.slug(), toSlug(product.getName() + "-" + request.targetKeyword())),
                fallback(result.summary(), "Key buying points for " + product.getName() + "."),
                fallback(result.content(), "<h2>Summary</h2><p>Review the key pros and cons before buying.</p>"),
                fallback(result.metaTitle(), product.getName() + " review"),
                fallback(result.metaDescription(), "Pros, cons, and buying points for " + product.getName() + "."),
                fallback(result.targetKeyword(), request.targetKeyword()),
                fallback(result.tistoryTags(), request.targetKeyword() + ", " + product.getName()));
    }

    private String callGeminiInteractionsApi(String prompt) {
        try {
            Map<String, Object> body = Map.of(
                    "model", appProperties.gemini().model(),
                    "system_instruction", developerInstruction(),
                    "input", prompt,
                    "store", false,
                    "generation_config", Map.of("temperature", 0.7)
            );
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(appProperties.gemini().baseUrl() + "/interactions"))
                    .timeout(Duration.ofSeconds(60))
                    .header("x-goog-api-key", appProperties.gemini().apiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Gemini API request failed. status=" + response.statusCode() + ", body=" + response.body());
            }
            return extractGeminiOutputText(objectMapper.readTree(response.body()));
        } catch (IOException exception) {
            throw new IllegalStateException("Gemini API request failed.", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Gemini API request was interrupted.", exception);
        }
    }

    private String extractGeminiOutputText(JsonNode response) {
        JsonNode outputText = response.path("output_text");
        if (outputText.isTextual() && !outputText.asText().isBlank()) {
            return outputText.asText();
        }

        JsonNode outputTextCamel = response.path("outputText");
        if (outputTextCamel.isTextual() && !outputTextCamel.asText().isBlank()) {
            return outputTextCamel.asText();
        }

        StringBuilder modelOutputText = new StringBuilder();
        for (JsonNode step : response.path("steps")) {
            String type = step.path("type").asText(step.path("step_type").asText(step.path("stepType").asText()));
            if (type.toLowerCase(Locale.ROOT).contains("model") || type.toLowerCase(Locale.ROOT).contains("output")) {
                appendTextFields(step, modelOutputText);
            }
        }
        if (!modelOutputText.isEmpty()) {
            return modelOutputText.toString();
        }

        StringBuilder anyText = new StringBuilder();
        appendTextFields(response, anyText);
        if (!anyText.isEmpty()) {
            return anyText.toString();
        }

        throw new IllegalStateException("Gemini API response did not contain text output. topLevelFields=" + topLevelFields(response));
    }

    private void appendTextFields(JsonNode node, StringBuilder text) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return;
        }
        if (node.isArray()) {
            for (JsonNode child : node) {
                appendTextFields(child, text);
            }
            return;
        }
        if (!node.isObject()) {
            return;
        }
        Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            if ("text".equals(field.getKey()) && field.getValue().isTextual()) {
                text.append(field.getValue().asText());
            } else {
                appendTextFields(field.getValue(), text);
            }
        }
    }

    private String topLevelFields(JsonNode response) {
        StringBuilder fields = new StringBuilder();
        response.fieldNames().forEachRemaining(field -> {
            if (!fields.isEmpty()) {
                fields.append(",");
            }
            fields.append(field);
        });
        return fields.toString();
    }

    private String callOpenAiResponsesApi(String prompt) {
        try {
            Map<String, Object> body = Map.of(
                    "model", appProperties.openai().model(),
                    "input", List.of(
                            Map.of(
                                    "role", "developer",
                                    "content", List.of(Map.of(
                                            "type", "input_text",
                                            "text", developerInstruction()))),
                            Map.of(
                                    "role", "user",
                                    "content", List.of(Map.of(
                                            "type", "input_text",
                                            "text", prompt))))
            );
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(appProperties.openai().baseUrl() + "/responses"))
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + appProperties.openai().apiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("OpenAI API request failed. status=" + response.statusCode() + ", body=" + response.body());
            }
            return extractOpenAiOutputText(objectMapper.readTree(response.body()));
        } catch (IOException exception) {
            throw new IllegalStateException("OpenAI API request failed.", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("OpenAI API request was interrupted.", exception);
        }
    }

    private String extractOpenAiOutputText(JsonNode response) {
        JsonNode outputText = response.path("output_text");
        if (outputText.isTextual()) {
            return outputText.asText();
        }
        StringBuilder text = new StringBuilder();
        for (JsonNode output : response.path("output")) {
            for (JsonNode content : output.path("content")) {
                JsonNode value = content.path("text");
                if (value.isTextual()) {
                    text.append(value.asText());
                }
            }
        }
        if (text.isEmpty()) {
            throw new IllegalStateException("OpenAI API response did not contain output text.");
        }
        return text.toString();
    }

    private String developerInstruction() {
        return """
                You write Korean affiliate review drafts for a Coupang Partners website.
                Return only valid JSON. Do not wrap it in Markdown.
                The JSON fields are: title, slug, summary, content, metaTitle, metaDescription, targetKeyword, tistoryTags.
                content must be safe HTML with h2, h3, p, ul, li tags only.
                tistoryTags must be comma-separated Korean or English tags for a Tistory blog.
                Do not invent exact performance claims, medical claims, warranty terms, discounts, or rankings.
                Keep the tone practical and useful for purchase decisions.
                """;
    }

    private String buildPrompt(ReviewDraftRequest request, Product product) {
        return """
                Write a Korean product review draft.

                Product name: %s
                Brand: %s
                Category: %s
                Price: %s
                Coupang product ID: %s
                Target keyword: %s
                Content type: %s
                Search intent: %s
                Audience: %s
                Tone: %s

                Requirements:
                - Write in Korean.
                - Keep affiliate trust high. Be practical, specific, and balanced.
                - Summary must be under 120 Korean characters.
                - metaTitle should be around 60 Korean characters.
                - metaDescription should be around 150 Korean characters.
                - slug must use only lowercase English letters, numbers, and hyphens.
                - tistoryTags must be a comma-separated string for Tistory tags.
                - content must include sections for summary, pros, cons, who should buy it, and what to check before buying.
                - Adapt the structure to the content type: recommendation, comparison, hands-on review, checklist, or promotion.
                """.formatted(
                product.getName(),
                fallback(product.getBrand(), "-"),
                product.getCategory().getName(),
                product.getPrice() == null ? "-" : product.getPrice().toPlainString(),
                fallback(product.getCoupangProductId(), "-"),
                request.targetKeyword(),
                request.contentType() == null ? "RECOMMENDATION" : request.contentType().name(),
                fallback(request.searchIntent(), "Compare before purchase and review pros and cons"),
                fallback(request.audience(), "Buyers looking for practical product information"),
                fallback(request.tone(), "Practical and concise"));
    }

    private ReviewDraftResult parseDraft(String outputText) {
        try {
            String json = extractJsonObject(stripCodeFence(outputText));
            return objectMapper.readValue(json, ReviewDraftResult.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("AI response was not valid draft JSON.", exception);
        }
    }

    private String stripCodeFence(String value) {
        String trimmed = value.trim();
        if (trimmed.startsWith("```")) {
            int firstLineEnd = trimmed.indexOf('\n');
            int lastFence = trimmed.lastIndexOf("```");
            if (firstLineEnd >= 0 && lastFence > firstLineEnd) {
                return trimmed.substring(firstLineEnd + 1, lastFence).trim();
            }
        }
        return trimmed;
    }

    private String extractJsonObject(String value) {
        int firstBrace = value.indexOf('{');
        int lastBrace = value.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            return value.substring(firstBrace, lastBrace + 1);
        }
        return value;
    }

    private String toSlug(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        String slug = NON_SLUG_CHARS.matcher(normalized).replaceAll("-")
                .replaceAll("(^-|-$)", "");
        return slug.isBlank() ? "review-draft" : slug;
    }

    private String requiredApiKeyMessage() {
        return switch (provider()) {
            case "openai" -> "OPENAI_API_KEY is not configured.";
            case "gemini" -> "GEMINI_API_KEY is not configured.";
            default -> "Unsupported AI provider: " + provider();
        };
    }

    private String fallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
