package com.scienceblog.blog.controller;

import com.scienceblog.blog.dto.UserInfo;
import com.scienceblog.blog.model.User;
import com.scienceblog.blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for user information and profile operations.
 * Provides endpoints for retrieving current user information and role details.
 *
 * Base URL: /api/user
 * CORS enabled for localhost:3000 and GitHub Pages deployment
 *
 * URL PATTERNS:
 * ============
 * GET /api/user/me                 - Get current authenticated user information
 * GET /api/user/verify-token       - Verify if current token is valid
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = {"http://localhost:3000", "https://shubhamop20.github.io"})
public class UserController {

    @Autowired
    private UserRepository userRepository;

    /**
     * Retrieves information about the currently authenticated user.
     * Protected endpoint - requires valid JWT token.
     * Returns user details including username, role, and whether they are an admin.
     *
     * This endpoint is used by the frontend to:
     * 1. Determine if user is logged in
     * 2. Display username/user info in UI
     * 3. Show/hide admin-only buttons (edit, delete, create article)
     *
     * URL: GET /api/user/me
     * Example: http://localhost:8080/api/user/me
     * Headers: Authorization: Bearer {jwt_token}
     *
     * Response (JSON):
     * {
     *   "id": 1,
     *   "username": "john_doe",
     *   "email": "john@example.com",
     *   "role": "ADMIN",
     *   "isAdmin": true,
     *   "createdDate": "2024-01-15T10:30:00"
     * }
     *
     * @return ResponseEntity with user information if authenticated, or 401 Unauthorized if not
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Check if user is authenticated
        if (authentication == null || !authentication.isAuthenticated() ||
            authentication.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(401).body("User not authenticated");
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(401).body("User not found");
        }

        // Return comprehensive user info
        return ResponseEntity.ok(new UserInfo(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole(),
            "ADMIN".equals(user.getRole()),
            user.getCreatedDate()
        ));
    }

    /**
     * Verifies if the current JWT token is valid.
     * Protected endpoint - only accessible if JWT token is valid.
     * Returns success if token validation passes and reaches this endpoint.
     *
     * URL: GET /api/user/verify-token
     * Example: http://localhost:8080/api/user/verify-token
     * Headers: Authorization: Bearer {jwt_token}
     *
     * Response (JSON): { "valid": true }
     *
     * @return ResponseEntity with validation status
     */
    @GetMapping("/verify-token")
    public ResponseEntity<?> verifyToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated() &&
            !authentication.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.ok(new java.util.HashMap<String, Object>() {{
                put("valid", true);
                put("username", authentication.getName());
            }});
        }

        return ResponseEntity.status(401).body("Token not valid or expired");
    }
}
