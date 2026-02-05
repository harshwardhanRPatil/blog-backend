package com.scienceblog.blog.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for user registration requests.
 * Contains credentials required for creating a new user account.
 *
 * Fields:
 * - username: Unique username for the user (must not exist in the database)
 * - email: Unique email address for the user (must not exist in the database)
 * - password: Plain-text password (will be encoded using BCrypt on the server)
 *
 * Validation:
 * - Username must be unique in the system
 * - Email must be unique in the system
 * - Password will be hashed before storage (BCrypt)
 *
 * Used by: AuthController.register() endpoint and AdminManagementController.createAdmin() endpoint
 * Request Format: POST /api/auth/register
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    /** The desired username for the new user account (must be unique) */
    private String username;

    /** The email address for the new user account (must be unique) */
    private String email;

    /** The plain-text password for the new account (will be encoded on the server side) */
    private String password;
}
