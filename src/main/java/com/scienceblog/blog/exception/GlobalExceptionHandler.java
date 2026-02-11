package com.scienceblog.blog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for REST API.
 * Handles exceptions thrown across all controllers and provides consistent error responses.
 *
 * Features:
 * - Handles ConcurrentUpdateException (version conflicts)
 * - Handles general RuntimeExceptions
 * - Provides detailed error information
 * - Returns appropriate HTTP status codes
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles ConcurrentUpdateException - when multiple users try to update the same article.
     *
     * Returns HTTP 409 Conflict status code.
     * User should:
     * 1. Refetch the article (which will have the latest version)
     * 2. Reapply their changes
     * 3. Retry the update
     *
     * @param ex the ConcurrentUpdateException
     * @param request the WebRequest
     * @return ResponseEntity with 409 Conflict status and error details
     */
    @ExceptionHandler(ConcurrentUpdateException.class)
    public ResponseEntity<Map<String, Object>> handleConcurrentUpdateException(
            ConcurrentUpdateException ex,
            WebRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("error", "Concurrent Update Conflict");
        body.put("message", ex.getMessage());
        body.put("description", "The article was modified by another user. Please refresh the article and retry your changes.");
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    /**
     * Handles general RuntimeExceptions.
     *
     * Returns HTTP 400 Bad Request status code.
     *
     * @param ex the RuntimeException
     * @param request the WebRequest
     * @return ResponseEntity with 400 Bad Request status and error details
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(
            RuntimeException ex,
            WebRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        body.put("message", ex.getMessage());
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles generic Exception - catch-all for unexpected errors.
     *
     * Returns HTTP 500 Internal Server Error status code.
     *
     * @param ex the Exception
     * @param request the WebRequest
     * @return ResponseEntity with 500 Internal Server Error status and error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(
            Exception ex,
            WebRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("error", "Internal Server Error");
        body.put("message", "An unexpected error occurred");
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles AccessDeniedException - when user lacks required permissions.
     *
     * Thrown when a user tries to access an endpoint they don't have permission for.
     * Example: Non-admin trying to create, update, or delete an article.
     *
     * Returns HTTP 403 Forbidden status code.
     *
     * @param ex the AccessDeniedException
     * @param request the WebRequest
     * @return ResponseEntity with 403 Forbidden status and error details
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDeniedException(
            AccessDeniedException ex,
            WebRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.FORBIDDEN.value());
        body.put("error", "Access Denied");
        body.put("message", "You do not have permission to access this resource");
        body.put("description", "Only administrators can perform this action");
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.FORBIDDEN);
    }

    /**
     * Handles authentication-related exceptions (invalid credentials, expired tokens, etc.).
     *
     * Thrown during login failures or when JWT token validation fails.
     * Examples: Wrong password, non-existent user, expired token.
     *
     * Returns HTTP 401 Unauthorized status code.
     *
     * @param ex the AuthenticationException
     * @param request the WebRequest
     * @return ResponseEntity with 401 Unauthorized status and error details
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthenticationException(
            AuthenticationException ex,
            WebRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.UNAUTHORIZED.value());
        body.put("error", "Unauthorized");
        body.put("message", "Authentication failed: Invalid credentials or expired token");
        body.put("description", "Please login again with valid credentials");
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handles BadCredentialsException - when password doesn't match.
     *
     * Thrown during login when the password is incorrect.
     *
     * Returns HTTP 401 Unauthorized status code.
     *
     * @param ex the BadCredentialsException
     * @param request the WebRequest
     * @return ResponseEntity with 401 Unauthorized status and error details
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentialsException(
            BadCredentialsException ex,
            WebRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.UNAUTHORIZED.value());
        body.put("error", "Bad Credentials");
        body.put("message", "Invalid username or password");
        body.put("description", "Please check your credentials and try again");
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handles validation errors from @Valid annotations.
     * Returns HTTP 400 Bad Request with detailed validation messages.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException ex,
            WebRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation Failed");

        // Collect all validation error messages
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());

        body.put("messages", errors);
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }
}
