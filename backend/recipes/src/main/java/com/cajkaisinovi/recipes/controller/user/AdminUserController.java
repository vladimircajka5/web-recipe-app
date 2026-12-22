package com.cajkaisinovi.recipes.controller.user;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.user.AdminUserDto;
import com.cajkaisinovi.recipes.service.user.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

// Handles user administration and administrator role management
@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    // ===== Dependencies =====

    @Autowired
    private IUserService userService;


    // ===== User retrieval =====

    @GetMapping
    public ResponseEntity<PageResponseDto<AdminUserDto>> getUsers(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page) {

        try {
            PageResponseDto<AdminUserDto> users = this.userService.findAllForAdministration(search, page);

            // OK
            return new ResponseEntity<>(users, HttpStatus.OK);

        } catch (IllegalArgumentException exception) {
            // BAD_REQUEST
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }


    // ===== Administrator role management =====

    @PatchMapping("/{id}/role")
    public ResponseEntity<AdminUserDto> updateAdminRole(
            @PathVariable("id") Long id,
            @RequestParam("admin") boolean admin,
            @AuthenticationPrincipal User administrator) {
        AdminUserDto updated = this.userService.updateAdminRole(id, administrator.getId(), admin);

        // NOT_FOUND
        if (updated == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // OK
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }
}
