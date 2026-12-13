package com.cajkaisinovi.recipes.controller;

import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.NotificationDto;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.service.INotificationService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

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
}
