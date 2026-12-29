package com.cajkaisinovi.recipes.controller.notification;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.notification.NotificationDto;
import com.cajkaisinovi.recipes.dto.notification.UpdateNotificationReadDto;
import com.cajkaisinovi.recipes.service.notification.INotificationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private static final int MAX_PAGE_SIZE = 50;

    @Autowired
    private INotificationService notificationService;


    // ===== Notification retrieval =====

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getMyNotifications(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @AuthenticationPrincipal User recipient) {

        if (invalidPagination(page, size)) {
            return badRequest("Invalid pagination parameters.");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));

        Page<NotificationDto> notifications = notificationService.findMyNotifications(recipient.getId(), pageable);
        return ResponseEntity.ok(new PageResponseDto<>(notifications));
    }


    // ===== Notification read status =====

    @PatchMapping(value = "/{id}/read")
    public ResponseEntity<?> updateReadStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateNotificationReadDto dto,
            BindingResult bindingResult,
            @AuthenticationPrincipal User recipient) {

        if (id <= 0) {
            return badRequest("Notification ID must be positive.");
        }

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().getFirst().getDefaultMessage();
            return badRequest(message != null ? message : "Invalid request data.");
        }

        Optional<NotificationDto> notification =
                notificationService.updateReadStatus(id, recipient.getId(), dto.getRead());

        if (notification.isEmpty()) {
            return new ResponseEntity<>(
                    Map.of("message", "Notification not found."),
                    HttpStatus.NOT_FOUND
            );
        }

        return ResponseEntity.ok(notification.get());
    }


    // ===== Notification helpers =====

    private boolean invalidPagination(int page, int size) {
        return page < 0 || size < 1 || size > MAX_PAGE_SIZE || (long) page * size > Integer.MAX_VALUE;
    }

    private ResponseEntity<Map<String, String>> badRequest(String message) {
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }
}