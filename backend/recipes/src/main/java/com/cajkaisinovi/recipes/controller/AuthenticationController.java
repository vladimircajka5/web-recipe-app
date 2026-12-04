package com.cajkaisinovi.recipes.controller;

import com.cajkaisinovi.recipes.dto.RegisterUserDto;
import com.cajkaisinovi.recipes.dto.UserDto;
import com.cajkaisinovi.recipes.service.IUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200", methods = {RequestMethod.GET, RequestMethod.POST})
@RequestMapping("/api/auth")
public class AuthenticationController {

    @Autowired
    private IUserService userService;

    @PostMapping(value = "/signup", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterUserDto dto) {

        UserDto registered = this.userService.register(dto);

        return new ResponseEntity<>(registered, HttpStatus.CREATED);
    }

    @GetMapping(value = "/check-username",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Boolean> checkUsername(@RequestParam("username") String username) {

        boolean exists = this.userService.existsByUsername(username);

        return new ResponseEntity<>(exists, HttpStatus.OK);
    }

    @GetMapping(value = "/check-email", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Boolean> checkEmail(@RequestParam("email") String email) {

        boolean exists = this.userService.existsByEmail(email);

        return new ResponseEntity<>(exists, HttpStatus.OK);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleRegistrationError(ResponseStatusException exception) {

        return new ResponseEntity<>( Map.of("message", exception.getReason()), exception.getStatusCode());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationError( MethodArgumentNotValidException exception) {

        return new ResponseEntity<>(Map.of("message", "Invalid registration data."), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataConflict(DataIntegrityViolationException exception) {

        return new ResponseEntity<>(Map.of("message", "Registration data conflicts with existing data."), HttpStatus.CONFLICT);
    }
}