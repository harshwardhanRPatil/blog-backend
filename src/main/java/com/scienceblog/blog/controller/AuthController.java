package com.scienceblog.blog.controller;

import com.scienceblog.blog.dto.LoginRequest;
import com.scienceblog.blog.dto.LoginResponse;
import com.scienceblog.blog.dto.RegisterRequest;
import com.scienceblog.blog.model.User;
import com.scienceblog.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for user authentication.
 * Handles user registration and login operations.
 * Returns JWT tokens for authenticated users.
 *
 * Base URL: /api/auth
 * CORS enabled for localhost:3000 and GitHub Pages deployment
 *
 * URL PATTERNS:
 * ============
 * POST /api/auth/register  - Register a new user
 * POST /api/auth/login     - Login user and get JWT token
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "https://shubhamop20.github.io"})
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    /**
     * Registers a new user in the system.
     * Public endpoint - accessible to all users without authentication.
     * Creates a new user account with default "USER" role.
     * Validates that username and email are unique before creating the account.
     *
     * URL: POST /api/auth/register
     * Example: http://localhost:8080/api/auth/register
     *
     * Request Body (JSON):
     * {
     *   "username": "john_doe",
     *   "email": "john@example.com",
     *   "password": "password123"
     * }
     *
     * @param request RegisterRequest object containing username, email, and password
     * @return ResponseEntity with success message (HTTP 200) or error message (HTTP 400)
     *         Error scenarios: username already exists, email already exists
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User user = userService.registerUser(request);
            return ResponseEntity.ok().body("User registered successfully: " + user.getUsername());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Authenticates a user and returns a JWT token.
     * Public endpoint - accessible to all users without authentication.
     * Validates username and password credentials against stored user accounts.
     * Returns a JWT token that can be used for subsequent authenticated requests.
     * Token should be sent in Authorization header as: "Bearer {token}"
     *
     * URL: POST /api/auth/login
     * Example: http://localhost:8080/api/auth/login
     *
     * Request Body (JSON):
     * {
     *   "username": "john_doe",
     *   "password": "password123"
     * }
     *
     * Response (JSON):
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "username": "john_doe",
     *   "role": "USER"
     * }
     *
     * @param request LoginRequest object containing username and password
     * @return ResponseEntity with LoginResponse containing JWT token, username, and role (HTTP 200)
     *         or error message (HTTP 400) if credentials are invalid
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.loginUser(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid username or password");
        }
    }
}
