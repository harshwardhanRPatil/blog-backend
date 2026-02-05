package com.scienceblog.blog.security;

import com.scienceblog.blog.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter for Spring Security.
 * Intercepts HTTP requests to validate JWT tokens and establish user authentication.
 * Runs once per request (extends OncePerRequestFilter).
 * Extracts the JWT token from the Authorization header, validates it, and sets up the security context.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    
    /**
     * Processes each HTTP request to extract and validate JWT tokens.
     * Executed once per request in the filter chain.
     *
     * Steps:
     * 1. Extract the JWT token from the Authorization header (format: "Bearer {token}")
     * 2. Extract the username from the token
     * 3. If username is found and not already authenticated:
     *    - Load user details from the database
     *    - Validate the token against the user details
     *    - Create an authentication token and set it in the security context
     * 4. Continue the filter chain
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param filterChain the filter chain to continue processing
     * @throws ServletException if an error occurs during servlet processing
     * @throws IOException if an I/O error occurs during processing
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) 
            throws ServletException, IOException {
        
        // Extract authorization header
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;
        
        // Extract token from "Bearer {token}" format
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7); // Remove "Bearer " prefix
            try {
                username = jwtService.extractUsername(token);
            } catch (Exception e) {
                logger.error("Error extracting username from token", e);
            }
        }
        
        // If we have a username and no existing authentication in the security context
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            
            // Validate the token against user details
            if (jwtService.validateToken(token, userDetails)) {
                // Create authentication token with the user's authorities (roles)
                UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Set the authentication in the security context
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        // Continue with the filter chain
        filterChain.doFilter(request, response);
    }
}
