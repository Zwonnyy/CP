package com.example.reviewaffiliate.product.domain;

import com.example.reviewaffiliate.category.domain.Category;
import com.example.reviewaffiliate.global.domain.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 100)
    private String brand;

    @Column(length = 1000)
    private String imageUrl;

    @Column(precision = 12, scale = 2)
    private BigDecimal price;

    @Column(length = 100)
    private String coupangProductId;

    protected Product() {
    }

    public Product(Category category, String name, String brand, String imageUrl, BigDecimal price, String coupangProductId) {
        this.category = category;
        this.name = name;
        this.brand = brand;
        this.imageUrl = imageUrl;
        this.price = price;
        this.coupangProductId = coupangProductId;
    }

    public void update(Category category, String name, String brand, String imageUrl, BigDecimal price, String coupangProductId) {
        this.category = category;
        this.name = name;
        this.brand = brand;
        this.imageUrl = imageUrl;
        this.price = price;
        this.coupangProductId = coupangProductId;
    }

    public Long getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCoupangProductId() {
        return coupangProductId;
    }
}
