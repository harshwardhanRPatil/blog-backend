package com.scienceblog.blog.repository;

import com.scienceblog.blog.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for Article entity.
 * Provides database access and query operations for articles.
 * Extends JpaRepository for standard CRUD operations (Create, Read, Update, Delete).
 * Includes custom query methods for filtering, searching, and archiving articles.
 */
@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    
    /**
     * Finds a published article by its unique slug.
     * Useful for retrieving articles by their URL identifier.
     *
     * @param slug the unique slug of the article
     * @return Optional containing the article if found, empty Optional otherwise
     */
    Optional<Article> findBySlug(String slug);
    
    /**
     * Retrieves all published articles sorted by publication date (newest first).
     * Public articles only - filters by isPublished = true.
     *
     * @return List of published articles ordered by publishedDate in descending order (newest first)
     */
    List<Article> findByIsPublishedTrueOrderByPublishedDateDesc();
    
    /**
     * Retrieves all published articles in a specific category.
     * Public articles only - filters by isPublished = true.
     * Articles are sorted by publication date (newest first).
     *
     * @param categoryId the ID of the category to filter by
     * @return List of published articles in the specified category ordered by publishedDate descending
     */
    List<Article> findByCategoryIdAndIsPublishedTrueOrderByPublishedDateDesc(Long categoryId);
    
    /**
     * Retrieves all published articles from a specific year.
     * Custom JPQL query for archive functionality.
     * Only returns published articles.
     *
     * @param year the year to filter articles by (extracted from publishedDate)
     * @return List of published articles from the specified year ordered by publishedDate descending
     */
    @Query("SELECT a FROM Article a WHERE a.isPublished = true " +
           "AND YEAR(a.publishedDate) = :year " +
           "ORDER BY a.publishedDate DESC")
    List<Article> findByYearArchive(@Param("year") int year);
    
    /**
     * Retrieves all distinct years for which published articles exist.
     * Custom JPQL query for archive year selection.
     * Useful for generating year dropdowns in archive navigation.
     *
     * @return List of years in descending order (newest years first)
     */
    @Query("SELECT DISTINCT YEAR(a.publishedDate) FROM Article a " +
           "WHERE a.isPublished = true ORDER BY YEAR(a.publishedDate) DESC")
    List<Integer> findDistinctYears();
    
    /**
     * Searches for published articles by keyword.
     * Custom JPQL query for full-text search functionality.
     * Searches in both article title and content fields (case-insensitive).
     *
     * @param keyword the search term to look for
     * @return List of published articles matching the keyword ordered by publishedDate descending
     */
    @Query("SELECT a FROM Article a WHERE a.isPublished = true " +
           "AND (LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(a.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY a.publishedDate DESC")
    List<Article> searchArticles(@Param("keyword") String keyword);

    /**
     * Retrieves all published articles from a specific year and category.
     * Custom JPQL query combining both archive year and category filters.
     * Only returns published articles.
     *
     * @param year the year to filter articles by (extracted from publishedDate)
     * @param categoryId the ID of the category to filter by
     * @return List of published articles from the specified year and category ordered by publishedDate descending
     */
    @Query("SELECT a FROM Article a WHERE a.isPublished = true " +
           "AND YEAR(a.publishedDate) = :year " +
           "AND a.category.id = :categoryId " +
           "ORDER BY a.publishedDate DESC")
    List<Article> findByYearAndCategory(@Param("year") int year, @Param("categoryId") Long categoryId);
}
