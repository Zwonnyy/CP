package com.example.reviewaffiliate.affiliate.domain;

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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "affiliate_links")
public class AffiliateLink extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AffiliateProvider provider;

    @Column(nullable = false, length = 1500)
    private String originalUrl;

    @Column(nullable = false, length = 1500)
    private String trackingUrl;

    @Column(nullable = false)
    private boolean active;

    protected AffiliateLink() {
    }

    public AffiliateLink(Product product, AffiliateProvider provider, String originalUrl, String trackingUrl, boolean active) {
        this.product = product;
        this.provider = provider;
        this.originalUrl = originalUrl;
        this.trackingUrl = trackingUrl;
        this.active = active;
    }

    public void update(AffiliateProvider provider, String originalUrl, String trackingUrl, boolean active) {
        this.provider = provider;
        this.originalUrl = originalUrl;
        this.trackingUrl = trackingUrl;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public AffiliateProvider getProvider() {
        return provider;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getTrackingUrl() {
        return trackingUrl;
    }

    public boolean isActive() {
        return active;
    }
}
