package com.cajkaisinovi.recipes.service.user;

import com.cajkaisinovi.recipes.dto.auth.ChangePasswordDto;
import com.cajkaisinovi.recipes.dto.auth.RegisterUserDto;
import com.cajkaisinovi.recipes.dto.auth.ResetPasswordDto;
import com.cajkaisinovi.recipes.dto.user.AdminUserDto;
import com.cajkaisinovi.recipes.dto.user.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// Manages user accounts, profiles, passwords and administrator roles
public interface IUserService {

    // ===== Registration =====

    UserDto register(RegisterUserDto dto);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);


    // ===== Account activation =====

    void activateAccount(String token);


    // ===== Password management =====

    void changePassword(Long userId, ChangePasswordDto dto);

    void forgotPassword(String email);

    void resetPassword(ResetPasswordDto dto);


    // ===== User profiles =====

    UserDto findById(Long userId);

    UserDto updateProfile(Long userId, UpdateUserProfileDto dto);


    // ===== User administration =====

    Page<AdminUserDto> findAllForAdministration(String search, Pageable pageable);

    AdminUserDto assignAdminRole(Long userId, Long administratorId);

    AdminUserDto removeAdminRole(Long userId, Long administratorId);
}