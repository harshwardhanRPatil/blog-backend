package com.scienceblog.blog.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for login responses.
 * Contains authentication credentials and user information returned after successful login.
 *
 * Fields:
 * - token: JWT token for authenticated requests
 * - username: The authenticated user's username
 * - role: The user's role (USER or ADMIN)
 *
 * Usage: Include the token in the Authorization header as "Bearer {token}" for subsequent requests
 * Response Format: POST /api/auth/login (HTTP 200)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    /** JWT token to be used for authenticating subsequent requests */
    private String token;

    /** The username of the authenticated user */
    private String username;

    /** The role of the user (USER or ADMIN) */
    private String role;
}
