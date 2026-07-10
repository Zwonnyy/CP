package com.example.reviewaffiliate.review.controller;

import com.example.reviewaffiliate.affiliate.domain.AffiliateLink;
import com.example.reviewaffiliate.affiliate.service.AffiliateLinkService;
import com.example.reviewaffiliate.category.domain.Category;
import com.example.reviewaffiliate.category.service.CategoryService;
import com.example.reviewaffiliate.global.config.AppProperties;
import com.example.reviewaffiliate.global.exception.NotFoundException;
import com.example.reviewaffiliate.review.domain.ReviewArticle;
import com.example.reviewaffiliate.review.service.ReviewContentSanitizer;
import com.example.reviewaffiliate.review.service.ReviewArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@Controller
public class ReviewPageController {

    private final ReviewArticleService reviewArticleService;
    private final CategoryService categoryService;
    private final AffiliateLinkService affiliateLinkService;
    private final AppProperties appProperties;
    private final ReviewContentSanitizer reviewContentSanitizer;

    public ReviewPageController(
            ReviewArticleService reviewArticleService,
            CategoryService categoryService,
            AffiliateLinkService affiliateLinkService,
            AppProperties appProperties,
            ReviewContentSanitizer reviewContentSanitizer
    ) {
        this.reviewArticleService = reviewArticleService;
        this.categoryService = categoryService;
        this.affiliateLinkService = affiliateLinkService;
        this.appProperties = appProperties;
        this.reviewContentSanitizer = reviewContentSanitizer;
    }

    @GetMapping("/")
    String home(Model model) {
        model.addAttribute("siteUrl", appProperties.siteUrl());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("articles", reviewArticleService.findLatestPublished());
        return "home";
    }

    @GetMapping("/reviews/{slug}")
    String reviewDetail(@PathVariable String slug, Model model) {
        ReviewArticle article = reviewArticleService.getPublishedBySlugAndIncreaseView(slug);
        Optional<AffiliateLink> affiliateLink = findActiveAffiliateLink(article);
        model.addAttribute("siteUrl", appProperties.siteUrl());
        model.addAttribute("article", article);
        model.addAttribute("sanitizedContent", reviewContentSanitizer.sanitize(article.getContent()));
        model.addAttribute("product", article.getProduct());
        model.addAttribute("category", article.getCategory());
        model.addAttribute("affiliateLink", affiliateLink.orElse(null));
        model.addAttribute("canonicalUrl", appProperties.siteUrl() + "/reviews/" + article.getSlug());
        return "review/detail";
    }

    @GetMapping("/categories/{slug}")
    String category(@PathVariable String slug, Model model) {
        Category category = categoryService.getBySlug(slug);
        model.addAttribute("siteUrl", appProperties.siteUrl());
        model.addAttribute("category", category);
        model.addAttribute("articles", reviewArticleService.findPublishedByCategorySlug(slug));
        return "category/detail";
    }

    private Optional<AffiliateLink> findActiveAffiliateLink(ReviewArticle article) {
        try {
            return Optional.of(affiliateLinkService.getActiveByProduct(article.getProduct()));
        } catch (NotFoundException exception) {
            return Optional.empty();
        }
    }
}
