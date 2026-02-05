package com.scienceblog.blog.repository;

import com.scienceblog.blog.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Spring Data JPA Repository for Category entity.
 * Provides database access and query operations for categories.
 * Extends JpaRepository for standard CRUD operations (Create, Read, Update, Delete).
 * Includes custom query methods for finding categories by slug and name.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Finds a category by its unique URL-friendly slug.
     * Useful for SEO-friendly category lookups in URLs.
     *
     * @param slug the unique slug identifier of the category (e.g., "physics", "biology")
     * @return Optional containing the category if found, empty Optional otherwise
     */
    Optional<Category> findBySlug(String slug);

    /**
     * Finds a category by its unique display name.
     * Can be used to check if a category with a specific name already exists.
     *
     * @param name the unique name of the category
     * @return Optional containing the category if found, empty Optional otherwise
     */
    Optional<Category> findByName(String name);
}
