package com.cajkaisinovi.recipes.service.user;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.user.AdminUserDto;
import com.cajkaisinovi.recipes.dto.user.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import org.springframework.web.multipart.MultipartFile;

// Manages user profiles and administrator roles
public interface IUserService {

    // ===== User profiles =====

    UserDto findById(Long userId);

    UserDto updateProfile(Long userId, Long currentUserId, UpdateUserProfileDto dto, MultipartFile profilePicture);

    MediaFile findProfilePicture(Long userId, String mediaId);


    // ===== User administration =====

    PageResponseDto<AdminUserDto> findAllForAdministration(String search, int page);

    AdminUserDto updateAdminRole(Long userId, Long administratorId, boolean admin);
}