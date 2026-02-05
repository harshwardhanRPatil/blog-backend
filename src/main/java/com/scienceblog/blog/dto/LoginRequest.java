package com.scienceblog.blog.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for user login requests.
 * Contains credentials required for user authentication.
 *
 * Fields:
 * - username: The user's unique username
 * - password: The user's password (plain-text, will be encoded by the server)
 *
 * Used by: AuthController.login() endpoint
 * Request Format: POST /api/auth/login
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    /** The username of the user attempting to log in */
    private String username;

    /** The plain-text password of the user (will be encoded on the server side) */
    private String password;
}
