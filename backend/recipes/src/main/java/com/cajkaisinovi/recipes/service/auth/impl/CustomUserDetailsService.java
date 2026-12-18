package com.cajkaisinovi.recipes.service.auth.impl;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

// Loads user details required for authentication
// Adapted from the Spring Security exercise to support login by username or email
// and reject ambiguous user identifiers
@Service
public class CustomUserDetailsService implements UserDetailsService {

    // ===== Dependencies =====

    @Autowired
    private UserRepository userRepository;


    // ===== User retrieval =====

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<User> users = this.userRepository.findByUsernameOrEmail(username, username);

        if (users.isEmpty()) {
            throw new UsernameNotFoundException("User not found.");
        }

        if (users.size() > 1) {
            throw new UsernameNotFoundException("Ambiguous user identifier.");
        }

        return users.get(0);
    }
}