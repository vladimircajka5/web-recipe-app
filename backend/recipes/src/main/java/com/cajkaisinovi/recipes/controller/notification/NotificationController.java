package com.cajkaisinovi.recipes.controller.notification;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.notification.NotificationDto;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.notification.UpdateNotificationReadDto;
import com.cajkaisinovi.recipes.service.notification.INotificationService;
import jakarta.validation.Valid;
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

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    @Autowired
    private INotificationService notificationService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getMyNotifications(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @AuthenticationPrincipal User recipient) {

        if (page < 0
                || size < 1
                || size > 50
                || (long) page * size > Integer.MAX_VALUE) {

            return new ResponseEntity<>(Map.of("message", "Invalid pagination parameters."),                    HttpStatus.BAD_REQUEST);
        }

        Pageable pageable = PageRequest.of(page,size,Sort.by(Sort.Direction.DESC, "createdAt", "id"));

        Page<NotificationDto> notifications =
                notificationService.findMyNotifications(recipient.getId(), pageable);

        return new ResponseEntity<>(new PageResponseDto<>(notifications),HttpStatus.OK);
    }


    @PatchMapping(value = "/{id}/read")
    public ResponseEntity<?> updateReadStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateNotificationReadDto dto,
            BindingResult bindingResult,
            @AuthenticationPrincipal User recipient) {

        if (id <= 0) {
            return new ResponseEntity<>(
                    Map.of("message", "Notification ID must be positive."),
                    HttpStatus.BAD_REQUEST
            );
        }

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().get(0).getDefaultMessage();

            return new ResponseEntity<>(Map.of("message", message), HttpStatus.BAD_REQUEST);
        }

        Optional<NotificationDto> notification =
                notificationService.updateReadStatus(id, recipient.getId(), dto.getRead());

        if (notification.isEmpty()) {
            return new ResponseEntity<>(Map.of("message", "Notification not found."), HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(notification.get(), HttpStatus.OK);
    }
}
