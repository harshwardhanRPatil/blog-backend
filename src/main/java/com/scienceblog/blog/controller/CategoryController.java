package com.scienceblog.blog.controller;

import com.scienceblog.blog.model.Category;
import com.scienceblog.blog.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing categories.
 * Handles CRUD operations and retrieval of category data.
 *
 * Base URL: /api/categories
 * CORS enabled for localhost:3000 and GitHub Pages deployment
 *
 * URL PATTERNS:
 * ============
 * GET    /api/categories              - Get all categories
 * GET    /api/categories/{id}         - Get category by ID
 * GET    /api/categories/slug/{slug}  - Get category by slug
 * POST   /api/categories              - Create category (admin-only)
 * PUT    /api/categories/{id}         - Update category (admin-only)
 * DELETE /api/categories/{id}         - Delete category (admin-only)
 */
@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = {"http://localhost:3000", "https://shubhamop20.github.io"})
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    /**
     * Retrieves all categories from the database.
     * Public endpoint - accessible to all users.
     *
     * URL: GET /api/categories
     * Example: http://localhost:8080/api/categories
     *
     * @return ResponseEntity containing a list of all categories with HTTP 200 status
     */
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    /**
     * Retrieves a single category by its ID.
     * Public endpoint - accessible to all users.
     *
     * URL: GET /api/categories/{id}
     * Example: http://localhost:8080/api/categories/1
     *
     * @param id the unique identifier of the category to retrieve
     * @return ResponseEntity with the category if found (HTTP 200), or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        return categoryService.getCategoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Retrieves a category by its URL-friendly slug.
     * Public endpoint - accessible to all users.
     * Useful for SEO-friendly category lookups.
     *
     * URL: GET /api/categories/slug/{slug}
     * Example: http://localhost:8080/api/categories/slug/physics
     *
     * @param slug the unique slug identifier of the category (e.g., "physics", "chemistry")
     * @return ResponseEntity with the category if found (HTTP 200), or 404 if not found
     */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<Category> getCategoryBySlug(@PathVariable String slug) {
        return categoryService.getCategoryBySlug(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Creates a new category. Requires ADMIN role.
     * Only authorized administrators can create new categories.
     *
     * URL: POST /api/categories
     * Example: http://localhost:8080/api/categories
     * Headers: Authorization: Bearer {jwt_token}
     *
     * Request Body (JSON):
     * {
     *   "name": "Physics",
     *   "description": "Articles about physics and quantum mechanics"
     * }
     *
     * @param category the category object to be created (must contain name and optionally slug, description)
     * @return ResponseEntity with the created category (HTTP 200) or error message (HTTP 400)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createCategory(@Valid @RequestBody Category category) {
        try {
            Category createdCategory = categoryService.createCategory(category);
            return ResponseEntity.ok(createdCategory);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating category: " + e.getMessage());
        }
    }
    
    /**
     * Updates an existing category by ID. Requires ADMIN role.
     * Allows modification of category name, description, and slug.
     *
     * URL: PUT /api/categories/{id}
     * Example: http://localhost:8080/api/categories/1
     * Headers: Authorization: Bearer {jwt_token}
     *
     * Request Body (JSON):
     * {
     *   "name": "Advanced Physics",
     *   "description": "Updated description"
     * }
     *
     * @param id the unique identifier of the category to update
     * @param category the updated category data (name, description, slug)
     * @return ResponseEntity with the updated category (HTTP 200) or error message (HTTP 400)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @Valid @RequestBody Category category) {
        try {
            Category updatedCategory = categoryService.updateCategory(id, category);
            return ResponseEntity.ok(updatedCategory);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error updating category: " + e.getMessage());
        }
    }
    
    /**
     * Deletes a category by ID. Requires ADMIN role.
     * Removes the category from the database.
     *
     * URL: DELETE /api/categories/{id}
     * Example: http://localhost:8080/api/categories/1
     * Headers: Authorization: Bearer {jwt_token}
     *
     * @param id the unique identifier of the category to delete
     * @return ResponseEntity with success message (HTTP 200) or error message (HTTP 400)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.ok().body("Category deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error deleting category: " + e.getMessage());
        }
    }
}
