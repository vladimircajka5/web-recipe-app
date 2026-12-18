package com.cajkaisinovi.recipes.service.auth.impl;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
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

        User byUsername = this.userRepository.findByUsername(username);
        User byEmail = this.userRepository.findByEmail(username);

        if (byUsername != null && byEmail != null
                && !byUsername.getId().equals(byEmail.getId())) {

            throw new UsernameNotFoundException(
                    "Ambiguous user identifier.");
        }

        if (byUsername != null) {
            return byUsername;
        }

        if (byEmail != null) {
            return byEmail;
        }

        throw new UsernameNotFoundException("User not found.");
    }
}