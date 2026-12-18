package com.cajkaisinovi.recipes.controller.auth;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.auth.*;
import com.cajkaisinovi.recipes.dto.user.CurrentUserDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import com.cajkaisinovi.recipes.service.auth.IRefreshSessionService;
import com.cajkaisinovi.recipes.service.user.IUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Map;

// Handles authentication, registration, account activation and password management
@RestController
@CrossOrigin(origins = "http://localhost:4200", methods = {RequestMethod.GET, RequestMethod.POST})
@RequestMapping("/api/auth")
public class AuthenticationController {

    // ===== Dependencies =====

    @Autowired
    private IUserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private IRefreshSessionService refreshSessionService;


    // ===== Registration =====

    @PostMapping(value = "/signup", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterUserDto dto) {
        UserDto registered = this.userService.register(dto);

        // CREATED
        return new ResponseEntity<>(registered, HttpStatus.CREATED);
    }

    @GetMapping(value = "/check-username", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Boolean> checkUsername(@RequestParam("username") String username) {
        boolean exists = this.userService.existsByUsername(username);

        // OK
        return new ResponseEntity<>(exists, HttpStatus.OK);
    }

    @GetMapping(value = "/check-email", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Boolean> checkEmail(@RequestParam("email") String email) {
        boolean exists = this.userService.existsByEmail(email);

        // OK
        return new ResponseEntity<>(exists, HttpStatus.OK);
    }


    // ===== Account activation =====

    @PostMapping(value = "/activate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> activateAccount(@Valid @RequestBody ActivationTokenDto dto) {
        this.userService.activateAccount(dto.getToken());

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    // ===== Authentication and session management =====

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserTokenStateDto> createAuthenticationToken(
            @Valid @RequestBody JwtAuthenticationRequestDto authenticationRequest) {

        // UNAUTHORIZED
        if (authenticationRequest.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username, email or password.");
        }

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authenticationRequest.getUsername().trim(),
                            authenticationRequest.getPassword()));

        } catch (DisabledException exception) {
            // UNAUTHORIZED
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Your account has not been activated.");

        } catch (BadCredentialsException exception) {
            // UNAUTHORIZED
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username, email or password.");
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = (User) authentication.getPrincipal();

        // OK
        return new ResponseEntity<>(refreshSessionService.createSession(user), HttpStatus.OK);
    }

    @PostMapping(value = "/refresh", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserTokenStateDto> refresh(@Valid @RequestBody RefreshTokenDto dto) {
        // OK
        return new ResponseEntity<>(refreshSessionService.refresh(dto.getRefreshToken()), HttpStatus.OK);
    }

    @PostMapping(value = "/logout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenDto dto) {
        refreshSessionService.logout(dto.getRefreshToken());

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping(value = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CurrentUserDto> getCurrentUser(Authentication authentication) {
        User user = (User) authentication.getPrincipal();

        // OK
        return new ResponseEntity<>(new CurrentUserDto(user), HttpStatus.OK);
    }


    // ===== Password management =====

    @PostMapping(value = "/change-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordDto dto, Authentication authentication) {
        User user = (User) authentication.getPrincipal();

        this.userService.changePassword(user.getId(), dto);

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping(value = "/forgot-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordDto dto) {
        this.userService.forgotPassword(dto.getEmail());

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping(value = "/reset-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordDto dto) {
        this.userService.resetPassword(dto);

        // NO_CONTENT
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    // ===== Exception handling =====

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleRegistrationError(ResponseStatusException exception) {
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