package com.cajkaisinovi.recipes.controller.auth;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.auth.*;
import com.cajkaisinovi.recipes.dto.user.CurrentUserDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import com.cajkaisinovi.recipes.service.auth.IAuthService;
import com.cajkaisinovi.recipes.service.auth.IRefreshSessionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

// Handles authentication, registration, account activation and password management
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    // ===== Dependencies =====

    @Autowired
    private IAuthService authService;

    @Autowired
    private IRefreshSessionService refreshSessionService;


    // ===== Registration =====

    @PostMapping(value = "/signup", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterUserDto dto) {
        UserDto registered = this.authService.register(dto);

        // CREATED
        return new ResponseEntity<>(registered, HttpStatus.CREATED);
    }

    @GetMapping(value = "/check-identifier", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Boolean> checkIdentifier(@RequestParam("identifier") String identifier) {
        boolean exists = this.authService.existsByIdentifier(identifier);

        // OK
        return new ResponseEntity<>(exists, HttpStatus.OK);
    }


    // ===== Account activation =====

    @PostMapping(value = "/activate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> activateAccount(@Valid @RequestBody TokenDto dto) {
        this.authService.activateAccount(dto.getToken());

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    // ===== Authentication and session management =====

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserTokenStateDto> createAuthenticationToken(@Valid @RequestBody JwtAuthenticationRequestDto dto) {
        UserTokenStateDto result = this.authService.login(dto);

        // OK
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping(value = "/refresh", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserTokenStateDto> refresh(@Valid @RequestBody TokenDto dto) {
        UserTokenStateDto result = this.refreshSessionService.refresh(dto.getToken());

        // OK
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping(value = "/logout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> logout(@Valid @RequestBody TokenDto dto) {
        this.refreshSessionService.logout(dto.getToken());

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping(value = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CurrentUserDto> getCurrentUser(@AuthenticationPrincipal User user) {
        CurrentUserDto result = this.authService.getCurrentUser(user);

        // OK
        return new ResponseEntity<>(result, HttpStatus.OK);
    }


    // ===== Password management =====

    @PostMapping(value = "/change-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordDto dto, @AuthenticationPrincipal User user) {
        this.authService.changePassword(user.getId(), dto);

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping(value = "/forgot-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordDto dto) {
        this.authService.forgotPassword(dto.getEmail());

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping(value = "/reset-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordDto dto) {
        this.authService.resetPassword(dto);

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    // ===== Exception handling =====

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleAuthError(ResponseStatusException exception) {
        return new ResponseEntity<>(Map.of("message", exception.getReason()), exception.getStatusCode());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationError(MethodArgumentNotValidException exception) {
        // BAD_REQUEST
        return new ResponseEntity<>(Map.of("message", "Invalid request data."), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataConflict(DataIntegrityViolationException exception) {
        // CONFLICT
        return new ResponseEntity<>(Map.of("message", "Registration data conflicts with existing data."), HttpStatus.CONFLICT);
    }
}
