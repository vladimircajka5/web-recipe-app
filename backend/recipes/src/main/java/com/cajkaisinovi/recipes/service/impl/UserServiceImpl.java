package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.RegisterUserDto;
import com.cajkaisinovi.recipes.dto.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.UserDto;
import com.cajkaisinovi.recipes.repository.RecipeRepository;
import com.cajkaisinovi.recipes.repository.UserRepository;
import com.cajkaisinovi.recipes.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDto findById(Long userId) {

        Optional<User> found = this.userRepository.findById(userId);

        // NOT_FOUND
        if (found.isEmpty()) {
            return null;
        }

        // OK
        long recipeCount = this.recipeRepository.countByAuthorIdAndRemovedAtIsNull(userId);
        return new UserDto(found.get(), recipeCount);
    }

    @Override
    public UserDto updateProfile(Long userId, UpdateUserProfileDto dto) {

        Optional<User> found = this.userRepository.findById(userId);

        // NOT_FOUND
        if (found.isEmpty()) {
            return null;
        }

        User user = found.get();

        user.setProfilePictureUrl(dto.getProfilePictureUrl());
        user.setRegion(dto.getRegion());
        user.setBiography(dto.getBiography());

        User saved = this.userRepository.save(user);

        // OK
        long recipeCount = this.recipeRepository.countByAuthorIdAndRemovedAtIsNull(userId);
        return new UserDto(saved, recipeCount);
    }

    @Override
    public boolean existsByUsername(String username) {
        return this.userRepository.existsByUsername(username.trim())
                || this.userRepository.existsByEmail(username.trim());
    }

    @Override
    public boolean existsByEmail(String email) {
        return this.userRepository.existsByEmail(email.trim())
                || this.userRepository.existsByUsername(email.trim());
    }

    @Override
    public UserDto register(RegisterUserDto dto) {

        String username = dto.getUsername().trim();
        String email = dto.getEmail().trim();

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Passwords do not match."
            );
        }

        if (dto.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password is too long."
            );
        }

        if (this.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists."
            );
        }

        if (this.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists."
            );
        }

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(this.passwordEncoder.encode(dto.getPassword()));
        user.setEnabled(false);

        User saved = this.userRepository.save(user);

        return new UserDto(saved, 0);
    }
}