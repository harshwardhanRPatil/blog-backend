package com.scienceblog.blog.config;

import com.scienceblog.blog.security.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Spring Security configuration for the blog application.
 * Configures authentication, authorization, CORS, and JWT token validation.
 *
 * Security Features:
 * - Stateless session management (no server-side sessions)
 * - JWT token-based authentication
 * - CORS enabled for specified origins
 * - CSRF protection disabled (stateless API)
 * - Role-based access control (@PreAuthorize annotations)
 * - BCrypt password encoding
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Autowired
    private JwtAuthFilter jwtAuthFilter;
    
    /**
     * Configures the password encoder for the application.
     * Uses BCrypt algorithm for secure password hashing.
     * Applied to all user passwords before storage in the database.
     *
     * @return BCryptPasswordEncoder bean
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * Configures the authentication manager for the application.
     * Handles authentication requests using the provided authentication configuration.
     * Used for login operations to validate username and password.
     *
     * @param config the authentication configuration from Spring Security
     * @return the configured AuthenticationManager bean
     * @throws Exception if authentication manager creation fails
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
    /**
     * Configures the HTTP security filter chain.
     * Defines authorization rules, session management, and filter order.
     *
     * Configuration Details:
     * - Public endpoints: /api/auth/**, /api/articles/**, /api/categories/**
     * - Admin-only endpoints: /api/admin/**
     * - All other endpoints require authentication
     * - CSRF protection is disabled (stateless API)
     * - CORS is configured from corsConfigurationSource()
     * - Stateless session management (no cookies/server sessions)
     * - JwtAuthFilter is added before UsernamePasswordAuthenticationFilter
     *
     * @param http the HttpSecurity object to configure
     * @return the configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF protection (not needed for stateless API)
            .csrf(csrf -> csrf.disable())
            // Enable CORS with our custom configuration
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            // Configure authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public access to authentication endpoints
                .requestMatchers("/api/auth/**").permitAll()
                // Public access to article retrieval endpoints
                .requestMatchers("/api/articles/**").permitAll()
                // Public access to category retrieval endpoints
                .requestMatchers("/api/categories/**").permitAll()
                // Admin-only access to admin endpoints
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            // Use stateless session management (JWT-based, no server sessions)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            // Add JWT filter before the standard username/password authentication filter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    /**
     * Configures CORS (Cross-Origin Resource Sharing) for the application.
     * Allows requests from specified origins with specified methods and headers.
     *
     * Configuration Details:
     * - Allowed origins: localhost:3000, localhost:8080, GitHub Pages deployment
     * - Allowed methods: GET, POST, PUT, DELETE, OPTIONS
     * - Allowed headers: All (*)
     * - Credentials allowed: true (for sending authorization headers)
     *
     * @return the configured CorsConfigurationSource bean
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Set allowed origins for cross-origin requests
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",      // Local development frontend
            "http://localhost:8080",      // Local development alternative port
            "https://shubhamop20.github.io" // GitHub Pages deployment
        ));
        // Set allowed HTTP methods
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // Allow all headers (Authorization, Content-Type, etc.)
        configuration.setAllowedHeaders(Arrays.asList("*"));
        // Allow credentials (authorization headers) to be sent with requests
        configuration.setAllowCredentials(true);
        
        // Register configuration for all endpoints
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
