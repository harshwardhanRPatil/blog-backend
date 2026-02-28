package com.scienceblog.blog.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Service class for JWT (JSON Web Token) operations.
 * Handles token generation, validation, and claim extraction.
 * Uses HS256 (HMAC with SHA-256) algorithm for signing tokens.
 * Token expiration is configurable via application properties.
 */
@Service
public class JwtService {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private Long expiration;
    
    /**
     * Extracts the username from a JWT token.
     * Retrieves the subject claim which contains the username.
     *
     * @param token the JWT token string
     * @return the username encoded in the token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    /**
     * Extracts the expiration date from a JWT token.
     * Retrieves the expiration claim to check if token is still valid.
     *
     * @param token the JWT token string
     * @return the expiration date of the token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    /**
     * Extracts a specific claim from a JWT token using a custom resolver function.
     * Generic method allowing extraction of any claim from the token.
     *
     * @param <T> the type of the claim value
     * @param token the JWT token string
     * @param claimsResolver function to extract the desired claim from the token body
     * @return the value of the requested claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * Extracts all claims from a JWT token.
     * Parses the token signature and validates it using the secret key.
     * Internal method used for claim extraction.
     *
     * @param token the JWT token string
     * @return Claims object containing all token claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    /**
     * Checks if a JWT token has expired.
     * Compares the token's expiration date with the current time.
     * Internal helper method.
     *
     * @param token the JWT token string
     * @return true if token has expired, false if still valid
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    /**
     * Validates a JWT token against provided user details.
     * Checks both username match and token expiration status.
     * Should be called before using the token for authentication.
     *
     * @param token the JWT token string
     * @param userDetails the UserDetails object to validate against
     * @return true if token is valid and matches the user, false otherwise
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Generates a new JWT token for a user with their role.
     * Creates a token with the username as the subject and role as a claim.
     * Token expiration is set based on the configured expiration duration.
     *
     * @param userDetails the UserDetails object containing username and authorities
     * @return the generated JWT token string
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();

        // Extract roles/authorities and add to claims
        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(auth -> auth.getAuthority())
                .orElse("");

        claims.put("role", role);

        return createToken(claims, userDetails.getUsername());
    }
    
    /**
     * Creates a JWT token with claims and username.
     * Internal method that builds the token with signature.
     * Signs the token with the secret key using HS256 algorithm.
     * Sets the issued time and expiration time.
     *
     * @param claims Map of additional claims to include in the token
     * @param username the username to set as the subject of the token
     * @return the signed JWT token string
     */
    private String createToken(Map<String, Object> claims, String username) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    
    /**
     * Generates the signing key from the secret string.
     * Converts the secret string to bytes and creates an HMAC key.
     * Internal method used for token signing and validation.
     *
     * @return the signing Key object used for token operations
     */
    private Key getSignKey() {
        byte[] keyBytes = secret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
