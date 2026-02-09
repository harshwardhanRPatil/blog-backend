package com.scienceblog.blog.controller;

import com.scienceblog.blog.model.Article;
import com.scienceblog.blog.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for retrieving and searching articles.
 * Provides public access to published articles with various filtering and search capabilities.
 *
 * Base URL: /api/articles
 * CORS enabled for localhost:3000 and GitHub Pages deployment
 * Note: Article creation, update, and deletion are handled by AdminController
 *
 * URL PATTERNS:
 * ============
 * GET  /api/articles                           - Get all published articles
 * GET  /api/articles/{slug}                    - Get article by slug
 * GET  /api/articles/category/{categoryId}     - Get articles by category
 * GET  /api/articles/archive/{year}            - Get articles from year
 * GET  /api/articles/archive/{year}/category/{categoryId}  - Get articles from year and category
 * GET  /api/articles/archive/years             - Get available archive years
 * GET  /api/articles/search?keyword={keyword}  - Search articles
 */
@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = {"http://localhost:3000", "https://shubhamop20.github.io"})
public class ArticleController {
    
    @Autowired
    private ArticleService articleService;
    
    /**
     * Retrieves all published articles sorted by publication date (newest first).
     * Public endpoint - accessible to all users.
     * Only returns articles that have been marked as published.
     *
     * URL: GET /api/articles
     * Example: http://localhost:8080/api/articles
     *
     * @return ResponseEntity containing a list of all published articles ordered by publishedDate descending
     */
    @GetMapping
    public ResponseEntity<List<Article>> getAllArticles() {
        return ResponseEntity.ok(articleService.getAllPublishedArticles());
    }
    
    /**
     * Retrieves a single published article by its slug and increments view count.
     * Public endpoint - accessible to all users.
     * Each time an article is retrieved, its view count is automatically incremented.
     *
     * URL: GET /api/articles/{slug}
     * Example: http://localhost:8080/api/articles/quantum-physics-explained
     *
     * @param slug the unique URL-friendly slug identifier of the article (e.g., "quantum-physics-explained")
     * @return ResponseEntity with the article if found (HTTP 200) and incremented view count, or 404 if not found
     */
    @GetMapping("/{slug}")
    public ResponseEntity<Article> getArticleBySlug(@PathVariable String slug) {
        return articleService.getArticleBySlug(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Retrieves all published articles for a specific category.
     * Public endpoint - accessible to all users.
     * Articles are sorted by publication date (newest first).
     *
     * URL: GET /api/articles/category/{categoryId}
     * Example: http://localhost:8080/api/articles/category/1
     *
     * @param categoryId the unique identifier of the category to filter articles by
     * @return ResponseEntity containing a list of articles in the specified category ordered by publishedDate descending
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Article>> getArticlesByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(articleService.getArticlesByCategory(categoryId));
    }
    
    /**
     * Retrieves all published articles from a specific year.
     * Public endpoint - accessible to all users.
     * Useful for implementing archive functionality on the frontend.
     * Articles are sorted by publication date (newest first) within the specified year.
     *
     * URL: GET /api/articles/archive/{year}
     * Example: http://localhost:8080/api/articles/archive/2024
     *
     * @param year the year to filter articles by (e.g., 2024, 2023)
     * @return ResponseEntity containing a list of articles published in the specified year
     */
    @GetMapping("/archive/{year}")
    public ResponseEntity<List<Article>> getArchiveByYear(@PathVariable int year) {
        return ResponseEntity.ok(articleService.getArchiveByYear(year));
    }
    
    /**
     * Retrieves all published articles from a specific year and category.
     * Public endpoint - accessible to all users.
     * Useful for archive page with category filtering on the frontend.
     * Articles are sorted by publication date (newest first) within the specified year and category.
     *
     * URL: GET /api/articles/archive/{year}/category/{categoryId}
     * Example: http://localhost:8080/api/articles/archive/2024/category/1
     *
     * @param year the year to filter articles by (e.g., 2024, 2023)
     * @param categoryId the unique identifier of the category to filter by
     * @return ResponseEntity containing a list of articles published in the specified year and category
     */
    @GetMapping("/archive/{year}/category/{categoryId}")
    public ResponseEntity<List<Article>> getArchiveByYearAndCategory(@PathVariable int year, @PathVariable Long categoryId) {
        return ResponseEntity.ok(articleService.getArchiveByYearAndCategory(year, categoryId));
    }

    /**
     * Retrieves all distinct years for which published articles exist.
     * Public endpoint - accessible to all users.
     * Useful for generating year selection dropdowns or archive navigation on the frontend.
     *
     * URL: GET /api/articles/archive/years
     * Example: http://localhost:8080/api/articles/archive/years
     *
     * @return ResponseEntity containing a list of years in descending order
     */
    @GetMapping("/archive/years")
    public ResponseEntity<List<Integer>> getArchiveYears() {
        return ResponseEntity.ok(articleService.getArchiveYears());
    }
    
    /**
     * Searches published articles by keyword.
     * Public endpoint - accessible to all users.
     * Searches in both article title and content fields (case-insensitive).
     *
     * URL: GET /api/articles/search?keyword={keyword}
     * Example: http://localhost:8080/api/articles/search?keyword=quantum
     *
     * @param keyword the search term to look for in article titles and content
     * @return ResponseEntity containing a list of articles matching the keyword ordered by publishedDate descending
     */
    @GetMapping("/search")
    public ResponseEntity<List<Article>> searchArticles(@RequestParam String keyword) {
        return ResponseEntity.ok(articleService.searchArticles(keyword));
    }
}
