package com.cajkaisinovi.recipes.service.user;

import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.user.AdminUserDto;
import com.cajkaisinovi.recipes.dto.user.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;

// Manages user profiles and administrator roles
public interface IUserService {

    // ===== User profiles =====

    UserDto findById(Long userId);

    UserDto updateProfile(Long userId, Long currentUserId, UpdateUserProfileDto dto);


    // ===== User administration =====

    PageResponseDto<AdminUserDto> findAllForAdministration(String search, int page);

    AdminUserDto updateAdminRole(Long userId, Long administratorId, boolean admin);
}
