package com.example.reviewaffiliate.review.service;

import com.example.reviewaffiliate.affiliate.domain.AffiliateLink;
import com.example.reviewaffiliate.affiliate.service.AffiliateLinkService;
import com.example.reviewaffiliate.global.config.AppProperties;
import com.example.reviewaffiliate.global.exception.NotFoundException;
import com.example.reviewaffiliate.review.domain.ReviewArticle;
import com.example.reviewaffiliate.review.dto.TistoryExportView;
import org.springframework.stereotype.Service;

@Service
public class TistoryExportService {

    private final ReviewArticleService reviewArticleService;
    private final AffiliateLinkService affiliateLinkService;
    private final AppProperties appProperties;

    public TistoryExportService(
            ReviewArticleService reviewArticleService,
            AffiliateLinkService affiliateLinkService,
            AppProperties appProperties
    ) {
        this.reviewArticleService = reviewArticleService;
        this.affiliateLinkService = affiliateLinkService;
        this.appProperties = appProperties;
    }

    public TistoryExportView export(Long articleId) {
        ReviewArticle article = reviewArticleService.getWithProductAndCategoryById(articleId);
        LinkResult linkResult = findBuyLink(article);
        String disclosure = "쿠팡 파트너스 활동의 일환으로 일정액의 수수료를 제공받을 수 있습니다.";

        StringBuilder html = new StringBuilder();
        html.append("<p><strong>").append(disclosure).append("</strong></p>\n\n");
        html.append("<p>").append(escapeHtml(article.getSummary())).append("</p>\n\n");
        html.append(article.getContent()).append("\n\n");
        html.append("<p><a href=\"").append(escapeHtml(linkResult.buyLink())).append("\" target=\"_blank\" rel=\"nofollow sponsored\">");
        html.append(escapeHtml(article.getProduct().getName())).append(" 쿠팡에서 확인하기");
        html.append("</a></p>\n");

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
                article.getTistoryTags() != null && !article.getTistoryTags().isBlank(),
                article.isNoindex());
    }

    private LinkResult findBuyLink(ReviewArticle article) {
        try {
            AffiliateLink affiliateLink = affiliateLinkService.getActiveByProduct(article.getProduct());
            return new LinkResult(appProperties.siteUrl() + "/out/" + affiliateLink.getId() + "?articleId=" + article.getId(), true);
        } catch (NotFoundException exception) {
            return new LinkResult(appProperties.siteUrl() + "/reviews/" + article.getSlug(), false);
        }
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

    private record LinkResult(String buyLink, boolean hasAffiliateLink) {
    }
}
