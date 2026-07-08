package com.example.reviewaffiliate.review.dto;

import com.example.reviewaffiliate.review.domain.ArticleStat;

public record ArticleStatView(
        Long articleId,
        String title,
        String slug,
        String productName,
        String tistoryUrl,
        String operationStatus,
        long viewCount,
        long clickCount,
        double ctr
) {
    public static ArticleStatView from(ArticleStat stat) {
        long views = stat.getViewCount();
        long clicks = stat.getClickCount();
        return new ArticleStatView(
                stat.getReviewArticle().getId(),
                stat.getReviewArticle().getTitle(),
                stat.getReviewArticle().getSlug(),
                stat.getReviewArticle().getProduct().getName(),
                stat.getReviewArticle().getTistoryUrl(),
                stat.getReviewArticle().getOperationStatus().label(),
                views,
                clicks,
                views == 0 ? 0 : (double) clicks / views * 100);
    }
}
