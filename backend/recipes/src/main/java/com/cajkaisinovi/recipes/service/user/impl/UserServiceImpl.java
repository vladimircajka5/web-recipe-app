package com.cajkaisinovi.recipes.service.user.impl;

import com.cajkaisinovi.recipes.domain.user.Role;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.auth.ChangePasswordDto;
import com.cajkaisinovi.recipes.dto.auth.RegisterUserDto;
import com.cajkaisinovi.recipes.dto.auth.ResetPasswordDto;
import com.cajkaisinovi.recipes.dto.user.AdminUserDto;
import com.cajkaisinovi.recipes.dto.user.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;
import com.cajkaisinovi.recipes.repository.user.RoleRepository;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import com.cajkaisinovi.recipes.security.jwt.AccountTokenUtils;
import com.cajkaisinovi.recipes.service.auth.IEmailService;
import com.cajkaisinovi.recipes.service.user.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

// Manages user accounts, profiles, passwords and administrator roles
@Service
public class UserServiceImpl implements IUserService {

    // ===== Dependencies =====

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private IEmailService emailService;


    // ===== Configuration =====

    @Value("${app.frontend-url}")
    private String frontendUrl;


    // ===== Registration =====

    @Override
    @Transactional
    public UserDto register(RegisterUserDto dto) {

        String username = dto.getUsername().trim();
        String email = dto.getEmail().trim();

        // BAD_REQUEST
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match.");
        }

        // BAD_REQUEST
        if (dto.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is too long.");
        }

        // CONFLICT
        if (this.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists.");
        }

        // CONFLICT
        if (this.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists.");
        }

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(this.passwordEncoder.encode(dto.getPassword()));
        user.setEnabled(false);

        String activationToken = AccountTokenUtils.generateToken();

        user.setActivationTokenHash(AccountTokenUtils.hashToken(activationToken));
        user.setActivationExpiresAt(Timestamp.from(Instant.now().plus(24, ChronoUnit.HOURS)));

        User saved = this.userRepository.saveAndFlush(user);

        String activationLink = frontendUrl + "/activate-account?token=" + activationToken;

        this.emailService.sendEmail(
                email,
                "Activate your Web Recipe App account",
                "Welcome to Web Recipe App!\n\n"
                        + "Activate your account using the following link:\n\n"
                        + activationLink
                        + "\n\nThis link expires in 24 hours."
        );

        // CREATED
        return new UserDto(saved, 0);
    }

    // Checks both fields to avoid ambiguous login identifiers
    @Override
    public boolean existsByUsername(String username) {
        // OK
        return this.userRepository.existsByUsername(username.trim())
                || this.userRepository.existsByEmail(username.trim());
    }

    @Override
    public boolean existsByEmail(String email) {
        // OK
        return this.userRepository.existsByEmail(email.trim())
                || this.userRepository.existsByUsername(email.trim());
    }


    // ===== Account activation =====

    @Override
    @Transactional
    public void activateAccount(String token) {

        String tokenHash = AccountTokenUtils.hashToken(token);

        Optional<User> found = this.userRepository.findByActivationTokenHash(tokenHash);

        // BAD_REQUEST
        if (found.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired activation link.");
        }

        User user = found.get();

        Timestamp now = new Timestamp(System.currentTimeMillis());

        // BAD_REQUEST
        if (user.isEnabled()
                || user.getActivationExpiresAt() == null
                || !user.getActivationExpiresAt().after(now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired activation link.");
        }

        List<Role> roles = this.roleRepository.findByName("ROLE_USER");

        // INTERNAL_SERVER_ERROR
        if (roles.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "User role is not configured.");
        }

        // NO_CONTENT
        user.setEnabled(true);
        user.setRoles(roles);
        user.setActivationTokenHash(null);
        user.setActivationExpiresAt(null);

        this.userRepository.save(user);
    }


    // ===== Password management =====

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordDto dto) {

        Optional<User> found = this.userRepository.findOneById(userId);

        // NOT_FOUND
        if (found.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found.");
        }

        User user = found.get();

        // BAD_REQUEST
        if (dto.getCurrentPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect current password.");
        }

        // BAD_REQUEST
        if (!this.passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect current password.");
        }

        // BAD_REQUEST
        if (dto.getCurrentPassword().equals(dto.getNewPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The new password must be different.");
        }

        // NO_CONTENT
        saveNewPassword(user, dto.getNewPassword(), dto.getConfirmPassword());
    }

    @Override
    @Transactional
    public void forgotPassword(String email) {

        Optional<User> found = this.userRepository.findOneByEmail(email.trim());

        // Returns the same successful response for unknown or inactive accounts
        // NO_CONTENT
        if (found.isEmpty()) {
            return;
        }

        User user = found.get();

        // NO_CONTENT
        if (!user.isEnabled()) {
            return;
        }

        String token = AccountTokenUtils.generateToken();

        user.setPasswordResetTokenHash(AccountTokenUtils.hashToken(token));
        user.setPasswordResetExpiresAt(Timestamp.from(Instant.now().plus(30, ChronoUnit.MINUTES)));

        this.userRepository.saveAndFlush(user);

        String resetLink = this.frontendUrl + "/reset-password?token=" + token;

        // NO_CONTENT on successful email delivery
        this.emailService.sendEmail(
                user.getEmail(),
                "Reset your password",
                "Hello " + user.getUsername() + ",\n\n"
                        + "Use the following link to reset your password:\n\n"
                        + resetLink + "\n\n"
                        + "This link expires in 30 minutes "
                        + "and can only be used once.\n\n"
                        + "If you did not request a password reset, "
                        + "you can ignore this email."
        );
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordDto dto) {

        String tokenHash = AccountTokenUtils.hashToken(dto.getToken());

        Optional<User> found = this.userRepository.findByPasswordResetTokenHash(tokenHash);

        // BAD_REQUEST
        if (found.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired password reset link.");
        }

        User user = found.get();

        Timestamp now = new Timestamp(System.currentTimeMillis());

        // BAD_REQUEST
        if (!user.isEnabled()
                || user.getPasswordResetExpiresAt() == null
                || !user.getPasswordResetExpiresAt().after(now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired password reset link.");
        }

        // NO_CONTENT
        saveNewPassword(user, dto.getNewPassword(), dto.getConfirmPassword());
    }

    private void saveNewPassword(User user, String newPassword, String confirmPassword) {

        // BAD_REQUEST
        if (!newPassword.equals(confirmPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match.");
        }

        // BAD_REQUEST
        if (newPassword.isBlank() || newPassword.length() < 7) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must contain at least 7 characters.");
        }

        // BAD_REQUEST
        if (newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is too long.");
        }

        user.setPassword(this.passwordEncoder.encode(newPassword));

        // Invalidates any existing password reset link
        user.setPasswordResetTokenHash(null);
        user.setPasswordResetExpiresAt(null);

        this.userRepository.save(user);
    }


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