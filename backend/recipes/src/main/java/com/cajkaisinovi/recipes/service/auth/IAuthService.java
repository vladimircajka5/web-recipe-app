package com.cajkaisinovi.recipes.service.auth;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.auth.ChangePasswordDto;
import com.cajkaisinovi.recipes.dto.auth.JwtAuthenticationRequestDto;
import com.cajkaisinovi.recipes.dto.auth.RegisterUserDto;
import com.cajkaisinovi.recipes.dto.auth.ResetPasswordDto;
import com.cajkaisinovi.recipes.dto.auth.UserTokenStateDto;
import com.cajkaisinovi.recipes.dto.user.CurrentUserDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;

// Manages authentication, account registration, activation and passwords
public interface IAuthService {

    // ===== Registration =====

    UserDto register(RegisterUserDto dto);

    boolean existsByIdentifier(String identifier);


    // ===== Account activation =====

    void activateAccount(String token);


    // ===== Authentication =====

    UserTokenStateDto login(JwtAuthenticationRequestDto dto);

    CurrentUserDto getCurrentUser(User user);


    // ===== Password management =====

    void changePassword(Long userId, ChangePasswordDto dto);

    void forgotPassword(String email);

    void resetPassword(ResetPasswordDto dto);
}
