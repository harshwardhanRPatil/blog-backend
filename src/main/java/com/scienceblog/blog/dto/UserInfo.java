package com.scienceblog.blog.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for user information.
 * Contains detailed user profile information returned when querying current user or user details.
 *
 * Fields:
 * - id: Unique identifier of the user
 * - username: The user's unique username
 * - email: The user's email address
 * - role: The user's role (USER or ADMIN)
 * - isAdmin: Boolean flag indicating if user is admin (convenience field)
 * - createdDate: Account creation timestamp
 *
 * Usage:
 * - Response from GET /api/user/me (returns current logged-in user info)
 * - Used by frontend to determine if user is admin and show/hide admin buttons
 *
 * Response Format: GET /api/user/me (HTTP 200)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo {
    /** Unique identifier of the user */
    private Long id;

    /** The user's unique username for login */
    private String username;

    /** The user's email address */
    private String email;

    /** The user's role: "USER" or "ADMIN" */
    private String role;

    /** Boolean convenience field - true if role is ADMIN */
    private boolean isAdmin;

    /** The date and time when the user account was created */
    private LocalDateTime createdDate;
}
