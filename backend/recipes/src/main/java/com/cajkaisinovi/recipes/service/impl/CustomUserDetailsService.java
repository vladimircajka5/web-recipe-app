package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = this.userRepository.findByUsername(username);

        if (user == null) {
            user = this.userRepository.findByEmail(username);
        }

        if (user == null) {
            throw new UsernameNotFoundException("User not found.");
        }

        return user;
    }
}