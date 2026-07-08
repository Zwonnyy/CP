package com.example.reviewaffiliate.review.dto;

import com.example.reviewaffiliate.review.domain.ReviewArticle;
import com.example.reviewaffiliate.review.domain.ReviewContentType;
import com.example.reviewaffiliate.review.domain.ReviewOperationStatus;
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
        String heroImageUrl,
        ReviewContentType contentType,
        ReviewOperationStatus operationStatus,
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
                article.getHeroImageUrl(),
                article.getContentType(),
                article.getOperationStatus(),
                article.isNoindex(),
                article.getStatus(),
                article.getPublishedAt());
    }
}
