package com.scienceblog.blog.security;

import com.scienceblog.blog.model.User;
import com.scienceblog.blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Implementation of Spring Security's UserDetailsService.
 * Loads user-specific data from the database during authentication.
 * Called by Spring Security to retrieve user information for validation.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Loads a user by username from the database.
     * Implemented from UserDetailsService interface.
     * Called during authentication process to retrieve user details.
     *
     * @param username the username to look up in the database
     * @return a Spring Security UserDetails object with username, password, and authorities (roles)
     * @throws UsernameNotFoundException if the user is not found in the database
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        // Create a Spring Security User with the database user's information
        // Adds "ROLE_" prefix to the role (e.g., "ADMIN" becomes "ROLE_ADMIN")
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
        );
    }
}
