package com.scienceblog.blog.controller;

import com.scienceblog.blog.dto.RegisterRequest;
import com.scienceblog.blog.model.User;
import com.scienceblog.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for administrator user management.
 * Handles admin-specific user operations such as creating new admin accounts.
 * All endpoints require ADMIN role authorization.
 *
 * Base URL: /api/admin/users
 * CORS enabled for localhost:3000 and GitHub Pages deployment
 * All endpoints require ADMIN role - only existing admins can manage other admins
 *
 * URL PATTERNS:
 * ============
 * POST /api/admin/users/create-admin  - Create new admin user
 */
@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = {"http://localhost:3000", "https://shubhamop20.github.io"})
@PreAuthorize("hasRole('ADMIN')")
public class AdminManagementController {
    
    @Autowired
    private UserService userService;
    
    /**
     * Creates a new admin user in the system.
     * Admin-only endpoint - requires ADMIN role.
     * Only existing admins can create new admin accounts.
     * The created user will have ADMIN role and can manage articles, categories, and create other admins.
     *
     * URL: POST /api/admin/users/create-admin
     * Example: http://localhost:8080/api/admin/users/create-admin
     * Headers: Authorization: Bearer {jwt_token}
     *
     * Request Body (JSON):
     * {
     *   "username": "admin_user",
     *   "email": "admin@example.com",
     *   "password": "strong_admin_password_123"
     * }
     *
     * Response (JSON):
     * {
     *   "message": "Admin created successfully: admin_user"
     * }
     *
     * @param request RegisterRequest object containing username, email, and password for the new admin
     * @return ResponseEntity with success message (HTTP 200) or error message (HTTP 400)
     *         Error scenarios: username already exists, email already exists
     */
    @PostMapping("/create-admin")
    public ResponseEntity<?> createAdmin(@RequestBody RegisterRequest request) {
        try {
            User admin = userService.createAdmin(
                request.getUsername(),
                request.getEmail(),
                request.getPassword()
            );
            return ResponseEntity.ok("Admin created successfully: " + admin.getUsername());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating admin: " + e.getMessage());
        }
    }
}
