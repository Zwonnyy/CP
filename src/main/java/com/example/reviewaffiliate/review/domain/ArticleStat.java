package com.example.reviewaffiliate.review.domain;

import com.example.reviewaffiliate.global.domain.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "article_stats")
public class ArticleStat extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "review_article_id", nullable = false, unique = true)
    private ReviewArticle reviewArticle;

    @Column(nullable = false)
    private long viewCount;

    @Column(nullable = false)
    private long clickCount;

    private LocalDateTime lastViewedAt;

    private LocalDateTime lastClickedAt;

    protected ArticleStat() {
    }

    public ArticleStat(ReviewArticle reviewArticle) {
        this.reviewArticle = reviewArticle;
    }

    public void increaseViewCount() {
        viewCount++;
        lastViewedAt = LocalDateTime.now();
    }

    public void increaseClickCount() {
        clickCount++;
        lastClickedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public ReviewArticle getReviewArticle() {
        return reviewArticle;
    }

    public long getViewCount() {
        return viewCount;
    }

    public long getClickCount() {
        return clickCount;
    }
}
