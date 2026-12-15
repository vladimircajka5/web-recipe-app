package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.dto.AdminUserDto;
import com.cajkaisinovi.recipes.dto.RegisterUserDto;
import com.cajkaisinovi.recipes.dto.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.UserDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IUserService {

    UserDto findById(Long userId);

    UserDto updateProfile(Long userId, UpdateUserProfileDto dto);

    UserDto register(RegisterUserDto dto);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Page<AdminUserDto> findAllForAdministration(
            String search,
            Pageable pageable
    );

    AdminUserDto assignAdminRole(
            Long userId,
            Long administratorId
    );

    AdminUserDto removeAdminRole(
            Long userId,
            Long administratorId
    );

    void activateAccount(String token);
}