package com.scienceblog.blog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application class for the Science Blog Backend API.
 *
 * Application Overview:
 * This is a RESTful API backend for a science blog platform built with Spring Boot.
 * It provides functionality for managing blog articles, categories, and user authentication.
 *
 * Key Features:
 * - User Authentication & Authorization: JWT token-based authentication
 * - Article Management: CRUD operations for blog articles (admin-only)
 * - Category Management: Organize articles into categories
 * - Search & Archive: Search articles by keyword and browse by date
 * - View Tracking: Track article view counts
 * - Role-Based Access Control: USER and ADMIN roles
 *
 * Database: PostgreSQL
 * Security: Spring Security with JWT tokens and BCrypt password encoding
 *
 * API Base URL: /api
 * Main Endpoints:
 * - /api/auth/** - Authentication (public)
 * - /api/articles/** - Article retrieval (public)
 * - /api/categories/** - Category retrieval (public)
 * - /api/admin/articles/** - Article management (admin-only)
 * - /api/admin/users/** - User management (admin-only)
 */
@SpringBootApplication
public class BlogApplication {
    public static void main(String[] args) {
        SpringApplication.run(BlogApplication.class, args);
    }
}
