package com.example.reviewaffiliate.review.service;

import com.example.reviewaffiliate.affiliate.domain.AffiliateLink;
import com.example.reviewaffiliate.affiliate.service.AffiliateLinkService;
import com.example.reviewaffiliate.global.config.AppProperties;
import com.example.reviewaffiliate.global.exception.NotFoundException;
import com.example.reviewaffiliate.review.domain.ReviewArticle;
import com.example.reviewaffiliate.review.dto.TistoryExportView;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class TistoryExportService {

    private final ReviewArticleService reviewArticleService;
    private final AffiliateLinkService affiliateLinkService;
    private final AppProperties appProperties;
    private final ReviewContentSanitizer reviewContentSanitizer;

    public TistoryExportService(
            ReviewArticleService reviewArticleService,
            AffiliateLinkService affiliateLinkService,
            AppProperties appProperties,
            ReviewContentSanitizer reviewContentSanitizer
    ) {
        this.reviewArticleService = reviewArticleService;
        this.affiliateLinkService = affiliateLinkService;
        this.appProperties = appProperties;
        this.reviewContentSanitizer = reviewContentSanitizer;
    }

    public TistoryExportView export(Long articleId) {
        ReviewArticle article = reviewArticleService.getWithProductAndCategoryById(articleId);
        LinkResult linkResult = findBuyLink(article);
        List<String> warnings = warnings(article, linkResult);

        StringBuilder html = new StringBuilder();
        html.append("<p><strong>이 포스팅은 쿠팡 파트너스 활동의 일환으로, 이에 따른 일정액의 수수료를 제공받습니다.</strong></p>\n\n");
        if (hasText(article.getHeroImageUrl())) {
            html.append("<p><img src=\"").append(escapeHtml(article.getHeroImageUrl())).append("\" alt=\"")
                    .append(escapeHtml(article.getTitle())).append("\" style=\"max-width:100%;height:auto;\"></p>\n\n");
        }
        html.append("<div style=\"border:1px solid #e5e7eb;padding:16px;border-radius:10px;background:#f9fafb;\">\n");
        html.append("<p><strong>한눈에 보기</strong></p>\n");
        html.append("<ul>\n");
        html.append("<li>상품: ").append(escapeHtml(article.getProduct().getName())).append("</li>\n");
        html.append("<li>카테고리: ").append(escapeHtml(article.getCategory().getName())).append("</li>\n");
        html.append("<li>가격: ").append(escapeHtml(formatPrice(article.getProduct().getPrice()))).append("</li>\n");
        html.append("<li>글 유형: ").append(escapeHtml(article.getContentType().label())).append("</li>\n");
        html.append("</ul>\n");
        html.append("</div>\n\n");
        html.append("<p>").append(escapeHtml(article.getSummary())).append("</p>\n\n");
        html.append(reviewContentSanitizer.sanitize(article.getContent())).append("\n\n");
        html.append("<p style=\"text-align:center;margin:28px 0;\">");
        html.append("<a href=\"").append(escapeHtml(linkResult.buyLink())).append("\" target=\"_blank\" rel=\"nofollow sponsored\" ");
        html.append("style=\"display:inline-block;padding:14px 22px;border-radius:8px;background:#dc2626;color:#fff;text-decoration:none;font-weight:700;\">");
        html.append(escapeHtml(article.getProduct().getName())).append(" 쿠팡에서 확인하기");
        html.append("</a></p>\n");
        html.append("<p style=\"font-size:13px;color:#666;\">구매 전 가격, 배송 조건, 상품 옵션은 쿠팡 상세 페이지에서 다시 확인하세요.</p>\n");

        return new TistoryExportView(
                article.getId(),
                article.getTitle(),
                html.toString(),
                article.getTistoryTags(),
                article.getTistoryUrl(),
                appProperties.tistory().writeUrl(),
                linkResult.buyLink(),
                linkResult.hasAffiliateLink(),
                true,
                hasText(article.getTistoryTags()),
                hasText(article.getHeroImageUrl()),
                article.getTitle().length() <= 60,
                article.getMetaDescription().length() <= 160,
                article.isNoindex(),
                warnings.isEmpty(),
                warnings);
    }

    private LinkResult findBuyLink(ReviewArticle article) {
        try {
            AffiliateLink affiliateLink = affiliateLinkService.getActiveByProduct(article.getProduct());
            return new LinkResult(appProperties.siteUrl() + "/out/" + affiliateLink.getId() + "?articleId=" + article.getId(), true);
        } catch (NotFoundException exception) {
            return new LinkResult(appProperties.siteUrl() + "/reviews/" + article.getSlug(), false);
        }
    }

    private List<String> warnings(ReviewArticle article, LinkResult linkResult) {
        List<String> warnings = new ArrayList<>();
        if (!linkResult.hasAffiliateLink()) {
            warnings.add("활성 쿠팡 파트너스 링크가 없습니다.");
        }
        if (!hasText(article.getTistoryTags())) {
            warnings.add("티스토리 태그가 비어 있습니다.");
        }
        if (!hasText(article.getHeroImageUrl())) {
            warnings.add("대표 이미지 URL이 없습니다.");
        }
        if (article.getTitle().length() > 60) {
            warnings.add("제목이 60자를 초과합니다.");
        }
        if (article.getMetaDescription().length() > 160) {
            warnings.add("메타 설명이 160자를 초과합니다.");
        }
        if (!article.isNoindex()) {
            warnings.add("자체 사이트 공개 페이지가 검색 노출될 수 있습니다. 티스토리 중심 운영이면 noindex를 권장합니다.");
        }
        return warnings;
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String formatPrice(BigDecimal price) {
        return price == null ? "상품 페이지 확인" : price.stripTrailingZeros().toPlainString() + "원";
    }

    private record LinkResult(String buyLink, boolean hasAffiliateLink) {
    }
}
