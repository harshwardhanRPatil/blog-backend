package com.scienceblog.blog.service;

import com.scienceblog.blog.model.Article;
import com.scienceblog.blog.repository.ArticleRepository;
import com.scienceblog.blog.exception.ConcurrentUpdateException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.jpa.JpaOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing articles in the blog system.
 * Handles all business logic related to article operations including CRUD operations,
 * publishing status management, view counting, and search functionality.
 * Automatically generates URL-friendly slugs from article titles.
 */
@Service
public class ArticleService {
    
    @Autowired
    private ArticleRepository articleRepository;
    
    // ==================== PUBLIC READ METHODS ====================
    // These methods retrieve published articles and are accessible from public endpoints

    /**
     * Retrieves all published articles from the database, ordered by publication date (newest first).
     * Public method - only returns articles marked as published.
     * Used by the public ArticleController to display articles to readers.
     *
     * @return List of all published articles sorted by publishedDate in descending order
     */
    public List<Article> getAllPublishedArticles() {
        return articleRepository.findByIsPublishedTrueOrderByPublishedDateDesc();
    }
    
    /**
     * Retrieves a single published article by its URL slug and increments its view count.
     * Public method - only returns published articles.
     * Automatically increments the article's view count each time it is accessed.
     *
     * @param slug the unique URL-friendly slug of the article (e.g., "quantum-physics-explained")
     * @return Optional containing the article with updated view count if found, empty Optional otherwise
     */
    public Optional<Article> getArticleBySlug(String slug) {
        Optional<Article> article = articleRepository.findBySlug(slug);
        article.ifPresent(a -> {
            a.setViewCount(a.getViewCount() + 1);
            articleRepository.save(a);
        });
        return article;
    }
    
    /**
     * Retrieves all published articles in a specific category, ordered by publication date (newest first).
     * Public method - only returns published articles from the specified category.
     *
     * @param categoryId the unique identifier of the category to filter by
     * @return List of published articles in the specified category sorted by publishedDate in descending order
     */
    public List<Article> getArticlesByCategory(Long categoryId) {
        return articleRepository.findByCategoryIdAndIsPublishedTrueOrderByPublishedDateDesc(categoryId);
    }
    
    /**
     * Retrieves all published articles from a specific year.
     * Public method - used for implementing archive functionality.
     *
     * @param year the year to filter articles by (e.g., 2024, 2023)
     * @return List of published articles from the specified year
     */
    public List<Article> getArchiveByYear(int year) {
        return articleRepository.findByYearArchive(year);
    }
    
    /**
     * Retrieves all distinct years for which published articles exist.
     * Public method - used to generate year selection for archive navigation.
     *
     * @return List of years in descending order (newest first)
     */
    public List<Integer> getArchiveYears() {
        return articleRepository.findDistinctYears();
    }
    
    /**
     * Searches published articles by keyword.
     * Public method - searches in article titles and content.
     * Performs case-insensitive partial matching on both title and content fields.
     *
     * @param keyword the search term to look for in article titles and content
     * @return List of published articles matching the keyword sorted by publishedDate in descending order
     */
    public List<Article> searchArticles(String keyword) {
        return articleRepository.searchArticles(keyword);
    }
    
    /**
     * Retrieves all published articles from a specific year and category.
     * Public method - combines both archive year and category filters.
     * Useful for archive page navigation with category filtering.
     *
     * @param year the year to filter articles by (e.g., 2024, 2023)
     * @param categoryId the unique identifier of the category to filter by
     * @return List of published articles from the specified year and category sorted by publishedDate in descending order
     */
    public List<Article> getArchiveByYearAndCategory(int year, Long categoryId) {
        return articleRepository.findByYearAndCategory(year, categoryId);
    }

    // ==================== ADMIN MANAGEMENT METHODS ====================
    // These methods handle full article management and are accessible from admin endpoints

    /**
     * Retrieves all articles from the database (both published and unpublished).
     * Admin-only method - returns all articles regardless of publication status.
     * Used by AdminController to display articles for management.
     *
     * @return List of all articles in the database
     */
    public List<Article> getAllArticles() {
        return articleRepository.findAll();
    }
    
    /**
     * Creates a new article in the database.
     * Admin-only method - stores the article with initial settings.
     * Automatically generates a URL-friendly slug from the title if not provided.
     * Sets the publishedDate to current time if not specified.
     *
     * @param article the Article object containing title, content, category, etc.
     *                Required fields: title, content
     * @return the created Article with generated ID and timestamps
     */
    @Transactional
    public Article createArticle(Article article) {
        // Generate slug from title if not provided
        if (article.getSlug() == null || article.getSlug().isEmpty()) {
            article.setSlug(generateSlug(article.getTitle()));
        }
        return articleRepository.save(article);
    }
    
    /**
     * Updates an existing article in the database.
     * Admin-only method - modifies article information and timestamps.
     * Preserves the article ID and updates all provided fields.
     * Automatically updates the updatedDate to current time.
     *
     * OPTIMISTIC LOCKING:
     * Uses version field to prevent lost updates from concurrent modifications.
     * If another user has updated the article since this user fetched it,
     * a ConcurrentUpdateException is thrown.
     * User must refetch the article and retry.
     *
     * @param id the unique identifier of the article to update
     * @param updatedArticle the Article object containing updated values (must include current version)
     * @return the updated Article object with new information
     * @throws RuntimeException if article with specified ID is not found
     * @throws ConcurrentUpdateException if the article was modified by another user (version conflict)
     */
    @Transactional
    public Article updateArticle(Long id, Article updatedArticle) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + id));
        
        article.setTitle(updatedArticle.getTitle());
        article.setContent(updatedArticle.getContent());
        article.setExcerpt(updatedArticle.getExcerpt());
        article.setCategory(updatedArticle.getCategory());
        article.setAuthor(updatedArticle.getAuthor());
        article.setFeaturedImageUrl(updatedArticle.getFeaturedImageUrl());
        article.setIsPublished(updatedArticle.getIsPublished());
        article.setTags(updatedArticle.getTags());
        
        if (updatedArticle.getSlug() != null && !updatedArticle.getSlug().isEmpty()) {
            article.setSlug(updatedArticle.getSlug());
        }
        
        try {
            return articleRepository.save(article);
        } catch (JpaOptimisticLockingFailureException e) {
            throw new ConcurrentUpdateException(
                "Article was modified by another user. Please refresh and try again. Article ID: " + id,
                e
            );
        }
    }
    
    /**
     * Deletes an article from the database.
     * Admin-only method - permanently removes the article.
     *
     * @param id the unique identifier of the article to delete
     * @throws RuntimeException if article with specified ID is not found
     */
    @Transactional
    public void deleteArticle(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new RuntimeException("Article not found with id: " + id);
        }
        articleRepository.deleteById(id);
    }
    
    // ==================== HELPER METHODS ====================

    /**
     * Generates a URL-friendly slug from a given text.
     * Converts text to lowercase, removes special characters, and replaces spaces with hyphens.
     * Used internally for automatic slug generation from article titles.
     * Example: "Quantum Physics Explained" -> "quantum-physics-explained"
     *
     * @param title the article title to convert into a slug
     * @return the generated slug string
     */
    private String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }
}
