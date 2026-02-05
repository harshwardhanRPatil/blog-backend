package com.scienceblog.blog.repository;

import com.scienceblog.blog.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Spring Data JPA Repository for User entity.
 * Provides database access and query operations for user accounts.
 * Extends JpaRepository for standard CRUD operations (Create, Read, Update, Delete).
 * Includes custom query methods for finding and validating users by username and email.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their unique username.
     * Used for authentication and user lookup operations.
     *
     * @param username the unique username to search for
     * @return Optional containing the user if found, empty Optional otherwise
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by their unique email address.
     * Can be used for email-based lookups or password recovery.
     *
     * @param email the unique email address to search for
     * @return Optional containing the user if found, empty Optional otherwise
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a user with the given username already exists.
     * Used during registration to validate username uniqueness.
     *
     * @param username the username to check for existence
     * @return true if a user with the username exists, false otherwise
     */
    Boolean existsByUsername(String username);

    /**
     * Checks if a user with the given email already exists.
     * Used during registration to validate email uniqueness.
     *
     * @param email the email to check for existence
     * @return true if a user with the email exists, false otherwise
     */
    Boolean existsByEmail(String email);
}
