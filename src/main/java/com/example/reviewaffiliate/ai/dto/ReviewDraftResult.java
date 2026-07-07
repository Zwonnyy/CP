package com.example.reviewaffiliate.ai.dto;

public record ReviewDraftResult(
        String title,
        String slug,
        String summary,
        String content,
        String metaTitle,
        String metaDescription,
        String targetKeyword,
        String tistoryTags
) {
}
