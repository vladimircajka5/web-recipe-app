package com.cajkaisinovi.recipes.service.auth.impl;

import com.cajkaisinovi.recipes.domain.user.Role;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.auth.ChangePasswordDto;
import com.cajkaisinovi.recipes.dto.auth.JwtAuthenticationRequestDto;
import com.cajkaisinovi.recipes.dto.auth.RegisterUserDto;
import com.cajkaisinovi.recipes.dto.auth.ResetPasswordDto;
import com.cajkaisinovi.recipes.dto.auth.UserTokenStateDto;
import com.cajkaisinovi.recipes.dto.user.CurrentUserDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import com.cajkaisinovi.recipes.repository.user.RoleRepository;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import com.cajkaisinovi.recipes.security.jwt.AccountTokenUtils;
import com.cajkaisinovi.recipes.service.auth.IAuthService;
import com.cajkaisinovi.recipes.service.auth.IEmailService;
import com.cajkaisinovi.recipes.service.auth.IRefreshSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

// Manages authentication, account registration, activation and passwords
@Service
public class AuthServiceImpl implements IAuthService {

    // ===== Constants =====

    private static final int MAX_PASSWORD_BYTES = 72;
    private static final int MIN_PASSWORD_LENGTH = 7;
    private static final int ACTIVATION_HOURS = 24;
    private static final int PASSWORD_RESET_MINUTES = 30;
    private static final String USER_ROLE = "ROLE_USER";


    // ===== Dependencies =====

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private IEmailService emailService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private IRefreshSessionService refreshSessionService;


    // ===== Configuration =====

    @Value("${app.frontend-url}")
    private String frontendUrl;


    // ===== Registration =====

    @Override
    @Transactional
    public UserDto register(RegisterUserDto dto) {
        String username = dto.getUsername().trim();
        String email = dto.getEmail().trim();

        validateRegistration(username, email, dto);

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(this.passwordEncoder.encode(dto.getPassword()));
        user.setEnabled(false);

        String token = AccountTokenUtils.generateToken();
        user.setActivationTokenHash(AccountTokenUtils.hashToken(token));
        user.setActivationExpiresAt(Timestamp.from(Instant.now().plus(ACTIVATION_HOURS, ChronoUnit.HOURS)));

        User saved = this.userRepository.saveAndFlush(user);
        sendActivationEmail(saved, token);

        // CREATED
        return new UserDto(saved, 0);
    }

    @Override
    public boolean existsByIdentifier(String identifier) {
        String value = identifier.trim();

        // OK
        return this.userRepository.existsByUsernameOrEmail(value, value);
    }

    // BAD_REQUEST for invalid registration data; CONFLICT for occupied identifiers
    private void validateRegistration(String username, String email, RegisterUserDto dto) {
        if (username.contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username cannot contain @.");
        }

        validateNewPassword(dto.getPassword(), dto.getConfirmPassword());

        if (this.existsByIdentifier(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists.");
        }

        if (this.existsByIdentifier(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists.");
        }
    }

    private void sendActivationEmail(User user, String token) {
        String activationLink = this.frontendUrl + "/activate-account?token=" + token;

        this.emailService.sendEmail(
                user.getEmail(),
                "Activate your Web Recipe App account",
                "Welcome to Web Recipe App!\n\n"
                        + "Activate your account using the following link:\n\n"
                        + activationLink
                        + "\n\nThis link expires in " + ACTIVATION_HOURS + " hours."
        );
    }


    // ===== Account activation =====

    @Override
    @Transactional
    public void activateAccount(String token) {
        String tokenHash = AccountTokenUtils.hashToken(token);
        User user = this.userRepository.findByActivationTokenHash(tokenHash).orElse(null);

        validateActivation(user);

        List<Role> roles = this.roleRepository.findByName(USER_ROLE);

        // INTERNAL_SERVER_ERROR
        if (roles.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "User role is not configured.");
        }

        user.setEnabled(true);
        user.setRoles(roles);
        user.setActivationTokenHash(null);
        user.setActivationExpiresAt(null);

        // NO_CONTENT
        this.userRepository.save(user);
    }

    // BAD_REQUEST if the activation link is invalid or expired
    private void validateActivation(User user) {
        if (user == null || user.isEnabled() || isExpired(user.getActivationExpiresAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired activation link.");
        }
    }


    // ===== Authentication =====

    @Override
    public UserTokenStateDto login(JwtAuthenticationRequestDto dto) {
        Authentication authentication = authenticate(dto);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = (User) authentication.getPrincipal();

        // OK
        return this.refreshSessionService.createSession(user);
    }

    @Override
    public CurrentUserDto getCurrentUser(User user) {
        // OK
        return new CurrentUserDto(user);
    }

    // UNAUTHORIZED for invalid credentials or inactive accounts
    private Authentication authenticate(JwtAuthenticationRequestDto dto) {
        if (isPasswordTooLong(dto.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username, email or password.");
        }

        UsernamePasswordAuthenticationToken credentials = new UsernamePasswordAuthenticationToken(
                dto.getUsername().trim(), dto.getPassword());

        try {
            return this.authenticationManager.authenticate(credentials);
        } catch (DisabledException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Your account has not been activated.");
        } catch (BadCredentialsException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username, email or password.");
        }
    }


    // ===== Password management =====

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordDto dto) {
        User user = this.userRepository.findOneById(userId).orElse(null);

        // NOT_FOUND
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found.");
        }

        validatePasswordChange(user, dto);

        // NO_CONTENT
        saveNewPassword(user, dto.getNewPassword(), dto.getConfirmPassword());
    }

    @Override
    @Transactional
    public void forgotPassword(String email) {
        User user = this.userRepository.findOneByEmail(email.trim()).orElse(null);

        // NO_CONTENT for unknown or inactive accounts to avoid revealing their existence
        if (user == null || !user.isEnabled()) {
            return;
        }

        String token = AccountTokenUtils.generateToken();
        user.setPasswordResetTokenHash(AccountTokenUtils.hashToken(token));
        user.setPasswordResetExpiresAt(Timestamp.from(Instant.now().plus(PASSWORD_RESET_MINUTES, ChronoUnit.MINUTES)));

        this.userRepository.saveAndFlush(user);

        // NO_CONTENT
        sendPasswordResetEmail(user, token);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordDto dto) {
        String tokenHash = AccountTokenUtils.hashToken(dto.getToken());
        User user = this.userRepository.findByPasswordResetTokenHash(tokenHash).orElse(null);

        validatePasswordReset(user);

        // NO_CONTENT
        saveNewPassword(user, dto.getNewPassword(), dto.getConfirmPassword());
    }

    // BAD_REQUEST if the current password is incorrect or the new password is unchanged
    private void validatePasswordChange(User user, ChangePasswordDto dto) {
        if (isPasswordTooLong(dto.getCurrentPassword())
                || !this.passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect current password.");
        }

        if (dto.getCurrentPassword().equals(dto.getNewPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The new password must be different.");
        }
    }

    // BAD_REQUEST if the password reset link is invalid or expired
    private void validatePasswordReset(User user) {
        if (user == null || !user.isEnabled() || isExpired(user.getPasswordResetExpiresAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired password reset link.");
        }
    }

    private void saveNewPassword(User user, String password, String confirmPassword) {
        validateNewPassword(password, confirmPassword);

        user.setPassword(this.passwordEncoder.encode(password));
        user.setPasswordResetTokenHash(null);
        user.setPasswordResetExpiresAt(null);

        this.userRepository.save(user);
    }

    private void sendPasswordResetEmail(User user, String token) {
        String resetLink = this.frontendUrl + "/reset-password?token=" + token;

        this.emailService.sendEmail(
                user.getEmail(),
                "Reset your password",
                "Hello " + user.getUsername() + ",\n\n"
                        + "Use the following link to reset your password:\n\n"
                        + resetLink + "\n\n"
                        + "This link expires in " + PASSWORD_RESET_MINUTES + " minutes "
                        + "and can only be used once.\n\n"
                        + "If you did not request a password reset, "
                        + "you can ignore this email."
        );
    }


    // ===== Shared validation =====

    // BAD_REQUEST if the passwords do not match or violate password requirements
    private void validateNewPassword(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match.");
        }

        if (password.isBlank() || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must contain at least 7 characters.");
        }

        if (isPasswordTooLong(password)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is too long.");
        }
    }

    // BCrypt limits passwords by UTF-8 byte count, not character count
    private boolean isPasswordTooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES;
    }

    private boolean isExpired(Timestamp expiresAt) {
        return expiresAt == null || expiresAt.getTime() <= System.currentTimeMillis();
    }
}
