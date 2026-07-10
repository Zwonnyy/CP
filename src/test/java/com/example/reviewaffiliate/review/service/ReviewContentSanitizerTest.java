package com.example.reviewaffiliate.review.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReviewContentSanitizerTest {

    private final ReviewContentSanitizer sanitizer = new ReviewContentSanitizer();

    @Test
    void removesScriptsAndEventHandlers() {
        String sanitized = sanitizer.sanitize("""
                <h2>요약</h2>
                <p onclick="alert(1)">좋은 상품입니다.</p>
                <script>alert(1)</script>
                """);

        assertThat(sanitized).contains("<h2>요약</h2>");
        assertThat(sanitized).contains("<p>좋은 상품입니다.</p>");
        assertThat(sanitized).doesNotContain("script", "onclick", "alert");
    }

    @Test
    void keepsHttpsLinksAndImagesOnly() {
        String sanitized = sanitizer.sanitize("""
                <p><a href="https://www.coupang.com/vp/products/1" target="_blank" rel="nofollow sponsored">확인</a></p>
                <p><a href="javascript:alert(1)">위험</a></p>
                <img src="https://image.example.com/a.jpg" alt="상품">
                <img src="data:text/html;base64,abc" alt="위험">
                """);

        assertThat(sanitized).contains("https://www.coupang.com/vp/products/1");
        assertThat(sanitized).contains("https://image.example.com/a.jpg");
        assertThat(sanitized).doesNotContain("javascript:", "data:text/html");
    }
}
