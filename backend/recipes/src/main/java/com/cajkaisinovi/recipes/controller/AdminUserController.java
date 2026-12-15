package com.cajkaisinovi.recipes.controller;

import com.cajkaisinovi.recipes.dto.AdminUserDto;
import com.cajkaisinovi.recipes.service.IUserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    @Autowired
    private IUserService userService;

    @GetMapping
    public ResponseEntity<List<AdminUserDto>> getUsers() {

        return new ResponseEntity<>(
                this.userService.findAllForAdministration(),
                HttpStatus.OK
        );
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<AdminUserDto> assignAdminRole(
            @PathVariable("id") Long id) {

        AdminUserDto updated =
                this.userService.assignAdminRole(id);

        if (updated == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(updated, HttpStatus.OK);
    }
}