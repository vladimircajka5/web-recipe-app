package com.cajkaisinovi.recipes.service.user;

import com.cajkaisinovi.recipes.dto.user.AdminUserDto;
import com.cajkaisinovi.recipes.dto.user.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// Manages user profiles and administrator roles
public interface IUserService {

    // ===== User profiles =====

    UserDto findById(Long userId);

    UserDto updateProfile(Long userId, UpdateUserProfileDto dto);


    // ===== User administration =====

    Page<AdminUserDto> findAllForAdministration(String search, Pageable pageable);

    AdminUserDto assignAdminRole(Long userId, Long administratorId);

    AdminUserDto removeAdminRole(Long userId, Long administratorId);
}
