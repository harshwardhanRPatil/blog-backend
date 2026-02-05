package com.scienceblog.blog.service;

import com.scienceblog.blog.model.Category;
import com.scienceblog.blog.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing categories in the blog system.
 * Handles all business logic related to category operations including CRUD operations.
 * Automatically generates URL-friendly slugs from category names.
 */
@Service
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    /**
     * Retrieves all categories from the database.
     * Public method - accessible from public endpoints.
     *
     * @return List of all categories in the database
     */
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
    
    /**
     * Retrieves a single category by its ID.
     * Public method - accessible from public endpoints.
     *
     * @param id the unique identifier of the category
     * @return Optional containing the category if found, empty Optional otherwise
     */
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }
    
    /**
     * Retrieves a category by its URL-friendly slug.
     * Public method - accessible from public endpoints.
     * Used for SEO-friendly category lookups in URLs.
     *
     * @param slug the unique slug identifier (e.g., "physics", "biology")
     * @return Optional containing the category if found, empty Optional otherwise
     */
    public Optional<Category> getCategoryBySlug(String slug) {
        return categoryRepository.findBySlug(slug);
    }
    
    /**
     * Creates a new category in the database.
     * Admin-only operation - handles category creation.
     * Automatically generates a slug from the category name if not provided.
     *
     * @param category the Category object to be created (must have at least a name)
     * @return the created Category with generated ID and auto-generated slug if needed
     */
    public Category createCategory(Category category) {
        if (category.getSlug() == null || category.getSlug().isEmpty()) {
            category.setSlug(generateSlug(category.getName()));
        }
        return categoryRepository.save(category);
    }
    
    /**
     * Updates an existing category in the database.
     * Admin-only operation - modifies category information.
     * Preserves the ID and only updates provided fields.
     *
     * @param id the unique identifier of the category to update
     * @param updatedCategory the Category object containing updated values
     * @return the updated Category object
     * @throws RuntimeException if category with specified ID is not found
     */
    public Category updateCategory(Long id, Category updatedCategory) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        category.setName(updatedCategory.getName());
        category.setDescription(updatedCategory.getDescription());
        
        if (updatedCategory.getSlug() != null && !updatedCategory.getSlug().isEmpty()) {
            category.setSlug(updatedCategory.getSlug());
        }
        
        return categoryRepository.save(category);
    }
    
    /**
     * Deletes a category from the database.
     * Admin-only operation - permanently removes category.
     *
     * @param id the unique identifier of the category to delete
     * @throws RuntimeException if category with specified ID is not found
     */
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }
    
    /**
     * Generates a URL-friendly slug from a given text.
     * Converts text to lowercase, removes special characters, and replaces spaces with hyphens.
     * Used internally for automatic slug generation.
     * Example: "Computer Science" -> "computer-science"
     *
     * @param name the text to convert into a slug
     * @return the generated slug string
     */
    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }
}
