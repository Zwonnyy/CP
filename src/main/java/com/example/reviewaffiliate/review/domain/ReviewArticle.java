package com.example.reviewaffiliate.review.domain;

import com.example.reviewaffiliate.category.domain.Category;
import com.example.reviewaffiliate.global.domain.BaseTimeEntity;
import com.example.reviewaffiliate.product.domain.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "review_articles")
public class ReviewArticle extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 250)
    private String title;

    @Column(nullable = false, unique = true, length = 200)
    private String slug;

    @Column(nullable = false, length = 500)
    private String summary;

    @Lob
    @Column(nullable = false)
    private String content;

    @Column(nullable = false, length = 250)
    private String metaTitle;

    @Column(nullable = false, length = 300)
    private String metaDescription;

    @Column(nullable = false, length = 150)
    private String targetKeyword;

    @Column(length = 1000)
    private String tistoryUrl;

    @Column(length = 500)
    private String tistoryTags;

    @Column(name = "noindex_enabled")
    private Boolean noindex;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReviewStatus status;

    private LocalDateTime publishedAt;

    protected ReviewArticle() {
    }

    public ReviewArticle(
            Product product,
            Category category,
            String title,
            String slug,
            String summary,
            String content,
            String metaTitle,
            String metaDescription,
            String targetKeyword,
            String tistoryUrl,
            String tistoryTags,
            boolean noindex,
            ReviewStatus status
    ) {
        this.product = product;
        this.category = category;
        this.title = title;
        this.slug = slug;
        this.summary = summary;
        this.content = content;
        this.metaTitle = metaTitle;
        this.metaDescription = metaDescription;
        this.targetKeyword = targetKeyword;
        this.tistoryUrl = tistoryUrl;
        this.tistoryTags = tistoryTags;
        this.noindex = noindex;
        this.status = status;
        if (status == ReviewStatus.PUBLISHED) {
            this.publishedAt = LocalDateTime.now();
        }
    }

    public void update(
            Product product,
            Category category,
            String title,
            String slug,
            String summary,
            String content,
            String metaTitle,
            String metaDescription,
            String targetKeyword,
            String tistoryUrl,
            String tistoryTags,
            boolean noindex,
            ReviewStatus status
    ) {
        this.product = product;
        this.category = category;
        this.title = title;
        this.slug = slug;
        this.summary = summary;
        this.content = content;
        this.metaTitle = metaTitle;
        this.metaDescription = metaDescription;
        this.targetKeyword = targetKeyword;
        this.tistoryUrl = tistoryUrl;
        this.tistoryTags = tistoryTags;
        this.noindex = noindex;
        setStatus(status);
    }

    public void publish() {
        setStatus(ReviewStatus.PUBLISHED);
    }

    public void hide() {
        setStatus(ReviewStatus.HIDDEN);
    }

    public void updateTistoryUrl(String tistoryUrl) {
        this.tistoryUrl = tistoryUrl;
    }

    private void setStatus(ReviewStatus status) {
        this.status = status;
        if (status == ReviewStatus.PUBLISHED && publishedAt == null) {
            publishedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public Category getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getSlug() {
        return slug;
    }

    public String getSummary() {
        return summary;
    }

    public String getContent() {
        return content;
    }

    public String getMetaTitle() {
        return metaTitle;
    }

    public String getMetaDescription() {
        return metaDescription;
    }

    public String getTargetKeyword() {
        return targetKeyword;
    }

    public String getTistoryUrl() {
        return tistoryUrl;
    }

    public String getTistoryTags() {
        return tistoryTags;
    }

    public boolean isNoindex() {
        return Boolean.TRUE.equals(noindex);
    }

    public ReviewStatus getStatus() {
        return status;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }
}
