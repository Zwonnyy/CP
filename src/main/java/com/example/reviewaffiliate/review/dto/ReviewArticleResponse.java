package com.example.reviewaffiliate.review.dto;

import com.example.reviewaffiliate.review.domain.ReviewArticle;
import com.example.reviewaffiliate.review.domain.ReviewStatus;

import java.time.LocalDateTime;

public record ReviewArticleResponse(
        Long id,
        Long productId,
        Long categoryId,
        String title,
        String slug,
        String summary,
        String metaTitle,
        String metaDescription,
        String targetKeyword,
        String tistoryUrl,
        String tistoryTags,
        boolean noindex,
        ReviewStatus status,
        LocalDateTime publishedAt
) {
    public static ReviewArticleResponse from(ReviewArticle article) {
        return new ReviewArticleResponse(
                article.getId(),
                article.getProduct().getId(),
                article.getCategory().getId(),
                article.getTitle(),
                article.getSlug(),
                article.getSummary(),
                article.getMetaTitle(),
                article.getMetaDescription(),
                article.getTargetKeyword(),
                article.getTistoryUrl(),
                article.getTistoryTags(),
                article.isNoindex(),
                article.getStatus(),
                article.getPublishedAt());
    }
}
