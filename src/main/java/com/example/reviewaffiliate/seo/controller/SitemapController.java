package com.example.reviewaffiliate.seo.controller;

import com.example.reviewaffiliate.category.domain.Category;
import com.example.reviewaffiliate.category.service.CategoryService;
import com.example.reviewaffiliate.global.config.AppProperties;
import com.example.reviewaffiliate.review.domain.ReviewArticle;
import com.example.reviewaffiliate.review.service.ReviewArticleService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SitemapController {

    private final ReviewArticleService reviewArticleService;
    private final CategoryService categoryService;
    private final AppProperties appProperties;

    public SitemapController(ReviewArticleService reviewArticleService, CategoryService categoryService, AppProperties appProperties) {
        this.reviewArticleService = reviewArticleService;
        this.categoryService = categoryService;
        this.appProperties = appProperties;
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    String sitemap() {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">");
        appendUrl(xml, appProperties.siteUrl(), null);
        for (Category category : categoryService.findAll()) {
            appendUrl(xml, appProperties.siteUrl() + "/categories/" + category.getSlug(), null);
        }
        for (ReviewArticle article : reviewArticleService.findPublishedForSitemap()) {
            appendUrl(
                    xml,
                    appProperties.siteUrl() + "/reviews/" + article.getSlug(),
                    article.getPublishedAt() == null ? null : article.getPublishedAt().toLocalDate().toString());
        }
        xml.append("</urlset>");
        return xml.toString();
    }

    private void appendUrl(StringBuilder xml, String loc, String lastmod) {
        xml.append("<url>");
        xml.append("<loc>").append(escapeXml(loc)).append("</loc>");
        if (lastmod != null) {
            xml.append("<lastmod>").append(lastmod).append("</lastmod>");
        }
        xml.append("</url>");
    }

    private String escapeXml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
