package com.cajkaisinovi.recipes.service.user.impl;

import com.cajkaisinovi.recipes.domain.user.Role;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.user.AdminUserDto;
import com.cajkaisinovi.recipes.dto.user.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;
import com.cajkaisinovi.recipes.repository.user.RoleRepository;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import com.cajkaisinovi.recipes.service.user.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

// Manages user profiles and administrator roles
@Service
public class UserServiceImpl implements IUserService {

    // ===== Dependencies =====

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private RoleRepository roleRepository;


    // ===== User profiles =====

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


    // ===== User administration =====

    @Override
    @Transactional(readOnly = true)
    public Page<AdminUserDto> findAllForAdministration(String search, Pageable pageable) {

        // OK
        return this.userRepository.findByEnabledTrueAndUsernameContainingIgnoreCase(search.trim(), pageable)
                .map(AdminUserDto::new);
    }

    @Override
    @Transactional
    public AdminUserDto assignAdminRole(Long userId, Long administratorId) {

        Role adminRole = lockAdminRole(administratorId);

        Optional<User> found = this.userRepository.findById(userId);

        // NOT_FOUND
        if (found.isEmpty()) {
            return null;
        }

        User user = found.get();

        // CONFLICT
        if (!user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The account is not active.");
        }

        // OK
        for (Role role : user.getRoles()) {
            if (role.getName().equals("ROLE_ADMIN")) {
                return new AdminUserDto(user);
            }
        }

        // OK
        user.getRoles().add(adminRole);

        User saved = this.userRepository.save(user);

        return new AdminUserDto(saved);
    }

    @Override
    @Transactional
    public AdminUserDto removeAdminRole(Long userId, Long administratorId) {

        lockAdminRole(administratorId);

        // CONFLICT
        if (userId.equals(administratorId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You cannot remove your own administrator role.");
        }

        Optional<User> found = this.userRepository.findById(userId);

        // NOT_FOUND
        if (found.isEmpty()) {
            return null;
        }

        User user = found.get();

        // Iterates backwards to avoid skipping elements when removing roles
        for (int i = user.getRoles().size() - 1; i >= 0; i--) {

            Role role = user.getRoles().get(i);

            if (role.getName().equals("ROLE_ADMIN")) {
                user.getRoles().remove(i);
            }
        }

        // OK
        User saved = this.userRepository.save(user);

        return new AdminUserDto(saved);
    }

    // Serializes administrator role changes and checks permissions after acquiring the lock
    private Role lockAdminRole(Long administratorId) {

        // INTERNAL_SERVER_ERROR
        Role adminRole = this.roleRepository.findOneByName("ROLE_ADMIN")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Administrator role is not configured."));

        // FORBIDDEN
        if (!this.userRepository.existsByIdAndEnabledTrueAndRoles_Name(administratorId, "ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator privileges are required.");
        }

        return adminRole;
    }
}
