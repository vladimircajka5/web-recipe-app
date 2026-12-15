package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.Role;
import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.AdminUserDto;
import com.cajkaisinovi.recipes.dto.RegisterUserDto;
import com.cajkaisinovi.recipes.dto.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.UserDto;
import com.cajkaisinovi.recipes.repository.RecipeRepository;
import com.cajkaisinovi.recipes.repository.RoleRepository;
import com.cajkaisinovi.recipes.repository.UserRepository;
import com.cajkaisinovi.recipes.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public UserDto findById(Long userId) {

        Optional<User> found = this.userRepository.findById(userId);

        // NOT_FOUND
        if (found.isEmpty()) {
            return null;
        }

        // OK
        long recipeCount = this.recipeRepository.countByAuthorId(userId);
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
        long recipeCount = this.recipeRepository.countByAuthorId(userId);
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

    @Override
    public List<AdminUserDto> findAllForAdministration() {

        List<User> users =
                this.userRepository
                        .findAllByEnabledTrueOrderByUsernameAsc();

        List<AdminUserDto> result = new ArrayList<>();

        for (User user : users) {
            result.add(new AdminUserDto(user));
        }

        return result;
    }

    @Override
    @Transactional
    public AdminUserDto assignAdminRole(Long userId) {

        Optional<User> found = this.userRepository.findById(userId);

        if (found.isEmpty()) {
            return null;
        }

        User user = found.get();

        if (!user.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "The account is not active."
            );
        }

        for (Role role : user.getRoles()) {

            if (role.getName().equals("ROLE_ADMIN")) {
                return new AdminUserDto(user);
            }
        }

        List<Role> adminRoles =
                this.roleRepository.findByName("ROLE_ADMIN");

        if (adminRoles.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Administrator role is not configured."
            );
        }

        user.getRoles().add(adminRoles.get(0));

        User saved = this.userRepository.save(user);

        return new AdminUserDto(saved);
    }
}