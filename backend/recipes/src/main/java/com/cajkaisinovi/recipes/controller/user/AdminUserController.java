package com.cajkaisinovi.recipes.controller.user;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.user.AdminUserDto;
import com.cajkaisinovi.recipes.service.user.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    // ===== Constants =====

    private static final int PAGE_SIZE = 5;


    // ===== Dependencies =====

    @Autowired
    private IUserService userService;


    // ===== User retrieval =====

    @GetMapping
    public ResponseEntity<PageResponseDto<AdminUserDto>> getUsers(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page) {

        // BAD_REQUEST
        if (page < 0 || page > Integer.MAX_VALUE / PAGE_SIZE) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("username").ascending());

        Page<AdminUserDto> users = this.userService.findAllForAdministration(search, pageable);

        // OK
        return new ResponseEntity<>(new PageResponseDto<>(users), HttpStatus.OK);
    }


    // ===== Administrator role management =====

    @PatchMapping("/{id}/role")
    public ResponseEntity<AdminUserDto> assignAdminRole(@PathVariable("id") Long id, @AuthenticationPrincipal User administrator) {
        AdminUserDto updated = this.userService.assignAdminRole(id, administrator.getId());

        // NOT_FOUND
        if (updated == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // OK
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    @DeleteMapping("/{id}/role")
    public ResponseEntity<AdminUserDto> removeAdminRole(@PathVariable("id") Long id, @AuthenticationPrincipal User administrator) {
        AdminUserDto updated = this.userService.removeAdminRole(id, administrator.getId());

        // NOT_FOUND
        if (updated == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // OK
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }
}