package com.scienceblog.blog.controller;

import com.scienceblog.blog.model.Article;
import com.scienceblog.blog.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for administrator article management.
 * Handles CRUD operations for articles. All endpoints require ADMIN role.
 * Admins can create, read, update, and delete all articles (both published and unpublished).
 *
 * Base URL: /api/admin/articles
 * CORS enabled for localhost:3000 and GitHub Pages deployment
 * All endpoints require ADMIN role authorization
 *
 * URL PATTERNS:
 * ============
 * GET    /api/admin/articles        - Get all articles (including unpublished)
 * POST   /api/admin/articles        - Create article
 * PUT    /api/admin/articles/{id}   - Update article
 * DELETE /api/admin/articles/{id}   - Delete article
 */
@RestController
@RequestMapping("/api/admin/articles")
@CrossOrigin(origins = {"http://localhost:3000", "https://shubhamop20.github.io"})
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private ArticleService articleService;
    
    /**
     * Retrieves all articles (both published and unpublished).
     * Admin-only endpoint - requires ADMIN role.
     * Unlike the public ArticleController which only returns published articles,
     * this returns all articles regardless of publication status.
     *
     * URL: GET /api/admin/articles
     * Example: http://localhost:8080/api/admin/articles
     * Headers: Authorization: Bearer {jwt_token}
     *
     * @return ResponseEntity containing a list of all articles in the database
     */
    @GetMapping
    public ResponseEntity<List<Article>> getAllArticles() {
        return ResponseEntity.ok(articleService.getAllArticles());
    }
    
    /**
     * Creates a new article in the system.
     * Admin-only endpoint - requires ADMIN role.
     * Automatically generates a slug from the title if not provided.
     * Sets timestamps for creation and update dates.
     *
     * URL: POST /api/admin/articles
     * Example: http://localhost:8080/api/admin/articles
     * Headers: Authorization: Bearer {jwt_token}
     *
     * Request Body (JSON):
     * {
     *   "title": "Quantum Physics Explained",
     *   "content": "Detailed article content here...",
     *   "excerpt": "Brief summary of the article",
     *   "categoryId": 1,
     *   "author": "Dr. Jane Smith",
     *   "featuredImageUrl": "https://example.com/image.jpg",
     *   "isPublished": true,
     *   "tags": "physics, quantum, mechanics"
     * }
     *
     * @param article the Article object containing title, content, category, etc.
     *                Required fields: title, content
     *                Optional fields: slug (auto-generated from title if not provided), author, featuredImageUrl, etc.
     * @return ResponseEntity with the created article (HTTP 200) or error message (HTTP 400)
     */
    @PostMapping
    public ResponseEntity<?> createArticle(@Valid @RequestBody Article article) {
        try {
            Article createdArticle = articleService.createArticle(article);
            return ResponseEntity.ok(createdArticle);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating article: " + e.getMessage());
        }
    }
    
    /**
     * Updates an existing article by ID.
     * Admin-only endpoint - requires ADMIN role.
     * Allows modification of all article fields except ID and timestamps.
     * Automatically updates the updatedDate field to current timestamp.
     *
     * URL: PUT /api/admin/articles/{id}
     * Example: http://localhost:8080/api/admin/articles/1
     * Headers: Authorization: Bearer {jwt_token}
     *
     * Request Body (JSON):
     * {
     *   "title": "Updated Title",
     *   "content": "Updated content",
     *   "excerpt": "Updated excerpt",
     *   "isPublished": true
     * }
     *
     * @param id the unique identifier of the article to update
     * @param article the updated Article object with new values
     * @return ResponseEntity with the updated article (HTTP 200) or error message (HTTP 400)
     *         Error scenarios: article not found with specified ID
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateArticle(@PathVariable Long id, @RequestBody Article article) {
        try {
            Article updatedArticle = articleService.updateArticle(id, article);
            return ResponseEntity.ok(updatedArticle);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error updating article: " + e.getMessage());
        }
    }
    
    /**
     * Deletes an article by ID.
     * Admin-only endpoint - requires ADMIN role.
     * Permanently removes the article from the database.
     *
     * URL: DELETE /api/admin/articles/{id}
     * Example: http://localhost:8080/api/admin/articles/1
     * Headers: Authorization: Bearer {jwt_token}
     *
     * @param id the unique identifier of the article to delete
     * @return ResponseEntity with success message (HTTP 200) or error message (HTTP 400)
     *         Error scenarios: article not found with specified ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteArticle(@PathVariable Long id) {
        try {
            articleService.deleteArticle(id);
            return ResponseEntity.ok().body("Article deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error deleting article: " + e.getMessage());
        }
    }
}
