package com.example.reviewaffiliate.review.service;

import com.example.reviewaffiliate.category.domain.Category;
import com.example.reviewaffiliate.category.service.CategoryService;
import com.example.reviewaffiliate.global.exception.NotFoundException;
import com.example.reviewaffiliate.product.domain.Product;
import com.example.reviewaffiliate.product.service.ProductService;
import com.example.reviewaffiliate.review.domain.ArticleStat;
import com.example.reviewaffiliate.review.domain.ReviewArticle;
import com.example.reviewaffiliate.review.domain.ReviewStatus;
import com.example.reviewaffiliate.review.dto.ArticleStatView;
import com.example.reviewaffiliate.review.dto.ReviewArticleRequest;
import com.example.reviewaffiliate.review.repository.ArticleStatRepository;
import com.example.reviewaffiliate.review.repository.ReviewArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReviewArticleService {

    private final ReviewArticleRepository reviewArticleRepository;
    private final ArticleStatRepository articleStatRepository;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final ReviewContentSanitizer reviewContentSanitizer;

    public ReviewArticleService(
            ReviewArticleRepository reviewArticleRepository,
            ArticleStatRepository articleStatRepository,
            ProductService productService,
            CategoryService categoryService,
            ReviewContentSanitizer reviewContentSanitizer
    ) {
        this.reviewArticleRepository = reviewArticleRepository;
        this.articleStatRepository = articleStatRepository;
        this.productService = productService;
        this.categoryService = categoryService;
        this.reviewContentSanitizer = reviewContentSanitizer;
    }

    @Transactional
    public ReviewArticle create(ReviewArticleRequest request) {
        Product product = productService.getById(request.productId());
        Category category = categoryService.getById(request.categoryId());
        ReviewArticle article = reviewArticleRepository.save(new ReviewArticle(
                product,
                category,
                request.title(),
                request.slug(),
                request.summary(),
                reviewContentSanitizer.sanitize(request.content()),
                request.metaTitle(),
                request.metaDescription(),
                request.targetKeyword(),
                request.tistoryUrl(),
                request.tistoryTags(),
                request.heroImageUrl(),
                request.contentTypeOrDefault(),
                request.operationStatusOrDefault(),
                request.noindexOrDefault(),
                request.status() == null ? ReviewStatus.DRAFT : request.status()));
        articleStatRepository.save(new ArticleStat(article));
        return article;
    }

    @Transactional
    public ReviewArticle update(Long id, ReviewArticleRequest request) {
        ReviewArticle article = getById(id);
        Product product = productService.getById(request.productId());
        Category category = categoryService.getById(request.categoryId());
        article.update(
                product,
                category,
                request.title(),
                request.slug(),
                request.summary(),
                reviewContentSanitizer.sanitize(request.content()),
                request.metaTitle(),
                request.metaDescription(),
                request.targetKeyword(),
                request.tistoryUrl(),
                request.tistoryTags(),
                request.heroImageUrl(),
                request.contentTypeOrDefault(),
                request.operationStatusOrDefault(),
                request.noindexOrDefault(),
                request.status() == null ? article.getStatus() : request.status());
        return article;
    }

    @Transactional
    public ReviewArticle publish(Long id) {
        ReviewArticle article = getById(id);
        article.publish();
        return article;
    }

    @Transactional
    public ReviewArticle hide(Long id) {
        ReviewArticle article = getById(id);
        article.hide();
        return article;
    }

    @Transactional
    public ReviewArticle getPublishedBySlugAndIncreaseView(String slug) {
        ReviewArticle article = reviewArticleRepository.findBySlugAndStatus(slug, ReviewStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Review article not found. slug=" + slug));
        ArticleStat stat = articleStatRepository.findByReviewArticle(article)
                .orElseGet(() -> articleStatRepository.save(new ArticleStat(article)));
        stat.increaseViewCount();
        return article;
    }

    public ReviewArticle getById(Long id) {
        return reviewArticleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Review article not found. id=" + id));
    }

    public ReviewArticle getWithProductAndCategoryById(Long id) {
        return reviewArticleRepository.findWithProductAndCategoryById(id)
                .orElseThrow(() -> new NotFoundException("Review article not found. id=" + id));
    }

    public List<ReviewArticle> findLatestPublished() {
        return reviewArticleRepository.findTop20ByStatusOrderByPublishedAtDesc(ReviewStatus.PUBLISHED);
    }

    public List<ReviewArticle> findPublishedByCategorySlug(String categorySlug) {
        return reviewArticleRepository.findByCategorySlugAndStatusOrderByPublishedAtDesc(categorySlug, ReviewStatus.PUBLISHED);
    }

    public List<ReviewArticle> findPublishedForSitemap() {
        return reviewArticleRepository.findByStatusOrderByPublishedAtDesc(ReviewStatus.PUBLISHED).stream()
                .filter(article -> !article.isNoindex())
                .toList();
    }

    public List<ReviewArticle> findAll() {
        return reviewArticleRepository.findAll();
    }

    public List<ArticleStatView> findStatViews() {
        return articleStatRepository.findAll().stream()
                .map(ArticleStatView::from)
                .toList();
    }

    @Transactional
    public void increaseClickCount(Long articleId) {
        ReviewArticle article = getById(articleId);
        ArticleStat stat = articleStatRepository.findByReviewArticle(article)
                .orElseGet(() -> articleStatRepository.save(new ArticleStat(article)));
        stat.increaseClickCount();
    }

    @Transactional
    public void updateTistoryUrl(Long articleId, String tistoryUrl) {
        ReviewArticle article = getById(articleId);
        article.updateTistoryUrl(tistoryUrl);
    }
}
