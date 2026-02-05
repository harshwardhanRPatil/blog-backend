package com.scienceblog.blog.service;

import com.scienceblog.blog.dto.LoginRequest;
import com.scienceblog.blog.dto.LoginResponse;
import com.scienceblog.blog.dto.RegisterRequest;
import com.scienceblog.blog.model.User;
import com.scienceblog.blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service class for managing user authentication and authorization.
 * Handles user registration, login, and admin creation.
 * Integrates with Spring Security for password encoding and authentication.
 * Generates JWT tokens for authenticated users.
 */
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    /**
     * Registers a new user in the system.
     * Public method - handles user self-registration.
     * Validates that username and email are unique before creating the account.
     * Automatically encodes the password using BCrypt hashing.
     * Assigns default "USER" role to newly registered users.
     *
     * @param request RegisterRequest containing username, email, and password
     * @return the created User object with generated ID
     * @throws RuntimeException if username already exists or email already exists
     */
    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        
        return userRepository.save(user);
    }
    
    /**
     * Authenticates a user and returns a JWT token.
     * Public method - handles user login operations.
     * Validates username and password credentials against stored user accounts.
     * Generates a JWT token valid for the configured expiration time.
     * Token must be included in subsequent requests as: "Authorization: Bearer {token}"
     *
     * @param request LoginRequest containing username and password
     * @return LoginResponse containing JWT token, username, and user role
     * @throws UsernameNotFoundException if credentials are invalid
     */
    public LoginResponse loginUser(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        if (authentication.isAuthenticated()) {
            String token = jwtService.generateToken(request.getUsername());
            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            
            return new LoginResponse(token, user.getUsername(), user.getRole());
        } else {
            throw new UsernameNotFoundException("Invalid username or password");
        }
    }
    
    /**
     * Creates a new admin user in the system.
     * Admin-only method - only existing admins can create other admins.
     * Automatically encodes the password using BCrypt hashing.
     * Assigns "ADMIN" role to the newly created user.
     *
     * @param username the unique username for the new admin
     * @param email the unique email address for the new admin
     * @param password the plain-text password to be encoded and stored
     * @return the created User object with ADMIN role
     */
    public User createAdmin(String username, String email, String password) {
        User admin = new User();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole("ADMIN");
        return userRepository.save(admin);
    }
}
