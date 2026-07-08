package com.example.reviewaffiliate.admin.controller;

import com.example.reviewaffiliate.affiliate.domain.AffiliateProvider;
import com.example.reviewaffiliate.affiliate.dto.AffiliateLinkHealth;
import com.example.reviewaffiliate.affiliate.dto.AffiliateLinkRequest;
import com.example.reviewaffiliate.affiliate.service.AffiliateLinkService;
import com.example.reviewaffiliate.ai.dto.ReviewDraftRequest;
import com.example.reviewaffiliate.ai.service.ReviewDraftAiService;
import com.example.reviewaffiliate.category.dto.CategoryRequest;
import com.example.reviewaffiliate.category.service.CategoryService;
import com.example.reviewaffiliate.product.dto.ProductRequest;
import com.example.reviewaffiliate.product.service.ProductService;
import com.example.reviewaffiliate.review.domain.ReviewContentType;
import com.example.reviewaffiliate.review.domain.ReviewOperationStatus;
import com.example.reviewaffiliate.review.domain.ReviewStatus;
import com.example.reviewaffiliate.review.dto.ReviewArticleRequest;
import com.example.reviewaffiliate.review.service.ReviewArticleService;
import com.example.reviewaffiliate.review.service.TistoryExportService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/ui")
public class AdminPageController {

    private final CategoryService categoryService;
    private final ProductService productService;
    private final AffiliateLinkService affiliateLinkService;
    private final ReviewArticleService reviewArticleService;
    private final ReviewDraftAiService reviewDraftAiService;
    private final TistoryExportService tistoryExportService;

    public AdminPageController(
            CategoryService categoryService,
            ProductService productService,
            AffiliateLinkService affiliateLinkService,
            ReviewArticleService reviewArticleService,
            ReviewDraftAiService reviewDraftAiService,
            TistoryExportService tistoryExportService
    ) {
        this.categoryService = categoryService;
        this.productService = productService;
        this.affiliateLinkService = affiliateLinkService;
        this.reviewArticleService = reviewArticleService;
        this.reviewDraftAiService = reviewDraftAiService;
        this.tistoryExportService = tistoryExportService;
    }

    @GetMapping({"", "/"})
    String dashboard(Model model) {
        model.addAttribute("categoryCount", categoryService.findAll().size());
        model.addAttribute("productCount", productService.findAll().size());
        model.addAttribute("reviewCount", reviewArticleService.findAll().size());
        model.addAttribute("reviews", reviewArticleService.findAll());
        model.addAttribute("stats", reviewArticleService.findStatViews());
        return "admin/dashboard";
    }

    @GetMapping("/stats")
    String stats(Model model) {
        model.addAttribute("stats", reviewArticleService.findStatViews());
        return "admin/stats";
    }

    @GetMapping("/categories")
    String categories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("request", new CategoryRequest("", "", ""));
        return "admin/categories";
    }

    @PostMapping("/categories")
    String createCategory(@ModelAttribute @Valid CategoryRequest request, RedirectAttributes redirectAttributes) {
        categoryService.create(request);
        redirectAttributes.addFlashAttribute("message", "카테고리를 저장했습니다.");
        return "redirect:/admin/ui/categories";
    }

    @GetMapping("/categories/{id}/edit")
    String editCategory(@PathVariable Long id, Model model) {
        var category = categoryService.getById(id);
        model.addAttribute("category", category);
        model.addAttribute("request", new CategoryRequest(category.getName(), category.getSlug(), category.getDescription()));
        return "admin/category-form";
    }

    @PostMapping("/categories/{id}")
    String updateCategory(@PathVariable Long id, @ModelAttribute @Valid CategoryRequest request, RedirectAttributes redirectAttributes) {
        categoryService.update(id, request);
        redirectAttributes.addFlashAttribute("message", "카테고리를 수정했습니다.");
        return "redirect:/admin/ui/categories";
    }

    @GetMapping("/products")
    String products(Model model) {
        model.addAttribute("products", productService.findAll());
        return "admin/products";
    }

    @GetMapping("/products/new")
    String newProduct(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("request", new ProductRequest(null, "", "", "", null, ""));
        return "admin/product-form";
    }

    @PostMapping("/products")
    String createProduct(@ModelAttribute @Valid ProductRequest request, RedirectAttributes redirectAttributes) {
        productService.create(request);
        redirectAttributes.addFlashAttribute("message", "상품을 저장했습니다.");
        return "redirect:/admin/ui/products";
    }

    @GetMapping("/products/{id}/edit")
    String editProduct(@PathVariable Long id, Model model) {
        var product = productService.getWithCategoryById(id);
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("request", new ProductRequest(
                product.getCategory().getId(),
                product.getName(),
                product.getBrand(),
                product.getImageUrl(),
                product.getPrice(),
                product.getCoupangProductId()));
        return "admin/product-form";
    }

    @PostMapping("/products/{id}")
    String updateProduct(@PathVariable Long id, @ModelAttribute @Valid ProductRequest request, RedirectAttributes redirectAttributes) {
        productService.update(id, request);
        redirectAttributes.addFlashAttribute("message", "상품을 수정했습니다.");
        return "redirect:/admin/ui/products";
    }

    @GetMapping("/products/{productId}/affiliate-links")
    String affiliateLinks(@PathVariable Long productId, Model model) {
        model.addAttribute("product", productService.getWithCategoryById(productId));
        model.addAttribute("links", affiliateLinkService.findByProductId(productId));
        model.addAttribute("providers", AffiliateProvider.values());
        model.addAttribute("request", new AffiliateLinkRequest(AffiliateProvider.COUPANG, "", "", true));
        return "admin/affiliate-links";
    }

    @PostMapping("/products/{productId}/affiliate-links")
    String createAffiliateLink(
            @PathVariable Long productId,
            @ModelAttribute @Valid AffiliateLinkRequest request,
            RedirectAttributes redirectAttributes
    ) {
        affiliateLinkService.create(productId, request);
        redirectAttributes.addFlashAttribute("message", "제휴 링크를 저장했습니다.");
        return "redirect:/admin/ui/products/" + productId + "/affiliate-links";
    }

    @GetMapping("/reviews")
    String reviews(Model model) {
        var reviews = reviewArticleService.findAll();
        Map<Long, AffiliateLinkHealth> affiliateHealth = reviews.stream()
                .collect(Collectors.toMap(
                        review -> review.getId(),
                        review -> affiliateLinkService.healthByProduct(review.getProduct())));
        model.addAttribute("reviews", reviews);
        model.addAttribute("affiliateHealth", affiliateHealth);
        return "admin/reviews";
    }

    @GetMapping("/reviews/new")
    String newReview(Model model) {
        model.addAttribute("products", productService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statuses", ReviewStatus.values());
        model.addAttribute("contentTypes", ReviewContentType.values());
        model.addAttribute("operationStatuses", ReviewOperationStatus.values());
        model.addAttribute("request", emptyReviewRequest());
        return "admin/review-form";
    }

    @PostMapping("/reviews")
    String createReview(@ModelAttribute @Valid ReviewArticleRequest request, RedirectAttributes redirectAttributes) {
        reviewArticleService.create(request);
        redirectAttributes.addFlashAttribute("message", "리뷰를 저장했습니다.");
        return "redirect:/admin/ui/reviews";
    }

    @GetMapping("/reviews/{id}/edit")
    String editReview(@PathVariable Long id, Model model) {
        var article = reviewArticleService.getWithProductAndCategoryById(id);
        model.addAttribute("article", article);
        model.addAttribute("products", productService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statuses", ReviewStatus.values());
        model.addAttribute("request", new ReviewArticleRequest(
                article.getProduct().getId(),
                article.getCategory().getId(),
                article.getTitle(),
                article.getSlug(),
                article.getSummary(),
                article.getContent(),
                article.getMetaTitle(),
                article.getMetaDescription(),
                article.getTargetKeyword(),
                article.getTistoryUrl(),
                article.getTistoryTags(),
                article.getHeroImageUrl(),
                article.getContentType(),
                article.getOperationStatus(),
                article.isNoindex(),
                article.getStatus()));
        model.addAttribute("contentTypes", ReviewContentType.values());
        model.addAttribute("operationStatuses", ReviewOperationStatus.values());
        return "admin/review-form";
    }

    @PostMapping("/reviews/{id}")
    String updateReview(@PathVariable Long id, @ModelAttribute @Valid ReviewArticleRequest request, RedirectAttributes redirectAttributes) {
        reviewArticleService.update(id, request);
        redirectAttributes.addFlashAttribute("message", "리뷰를 수정했습니다.");
        return "redirect:/admin/ui/reviews";
    }

    @PostMapping("/reviews/{id}/publish")
    String publishReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        reviewArticleService.publish(id);
        redirectAttributes.addFlashAttribute("message", "리뷰를 발행했습니다.");
        return "redirect:/admin/ui/reviews";
    }

    @PostMapping("/reviews/{id}/hide")
    String hideReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        reviewArticleService.hide(id);
        redirectAttributes.addFlashAttribute("message", "리뷰를 숨김 처리했습니다.");
        return "redirect:/admin/ui/reviews";
    }

    @GetMapping("/reviews/{id}/tistory-export")
    String tistoryExport(@PathVariable Long id, Model model) {
        model.addAttribute("export", tistoryExportService.export(id));
        return "admin/tistory-export";
    }

    @PostMapping("/reviews/{id}/tistory-url")
    String updateTistoryUrl(
            @PathVariable Long id,
            @RequestParam String tistoryUrl,
            RedirectAttributes redirectAttributes
    ) {
        reviewArticleService.updateTistoryUrl(id, tistoryUrl);
        redirectAttributes.addFlashAttribute("message", "티스토리 URL을 저장했습니다.");
        return "redirect:/admin/ui/reviews/" + id + "/tistory-export";
    }

    @GetMapping("/ai/review-draft")
    String newAiReviewDraft(Model model) {
        model.addAttribute("products", productService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("aiEnabled", reviewDraftAiService.enabled());
        model.addAttribute("aiProvider", reviewDraftAiService.provider());
        model.addAttribute("contentTypes", ReviewContentType.values());
        model.addAttribute("request", new ReviewDraftRequest(null, null, "", ReviewContentType.RECOMMENDATION, "", "", "Practical and concise"));
        return "admin/ai-review-draft";
    }

    @PostMapping("/ai/review-draft")
    String createAiReviewDraft(@ModelAttribute @Valid ReviewDraftRequest request, Model model) {
        model.addAttribute("products", productService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("aiEnabled", reviewDraftAiService.enabled());
        model.addAttribute("aiProvider", reviewDraftAiService.provider());
        model.addAttribute("contentTypes", ReviewContentType.values());

        try {
            var draft = reviewDraftAiService.generate(request);
            model.addAttribute("products", productService.findAll());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("statuses", ReviewStatus.values());
            model.addAttribute("contentTypes", ReviewContentType.values());
            model.addAttribute("operationStatuses", ReviewOperationStatus.values());
            model.addAttribute("request", new ReviewArticleRequest(
                    request.productId(),
                    request.categoryId(),
                    draft.title(),
                    draft.slug(),
                    draft.summary(),
                    draft.content(),
                    draft.metaTitle(),
                    draft.metaDescription(),
                    draft.targetKeyword(),
                    "",
                    draft.tistoryTags(),
                    "",
                    request.contentType() == null ? ReviewContentType.RECOMMENDATION : request.contentType(),
                    ReviewOperationStatus.REVIEWING,
                    true,
                    ReviewStatus.DRAFT));
            model.addAttribute("message", "AI 초안을 생성했습니다. 내용을 검수한 뒤 저장하세요.");
            return "admin/review-form";
        } catch (RuntimeException exception) {
            model.addAttribute("request", request);
            model.addAttribute("error", exception.getMessage());
            return "admin/ai-review-draft";
        }
    }

    private ReviewArticleRequest emptyReviewRequest() {
        return new ReviewArticleRequest(
                null,
                null,
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                ReviewContentType.RECOMMENDATION,
                ReviewOperationStatus.DRAFTING,
                true,
                ReviewStatus.DRAFT);
    }
}
