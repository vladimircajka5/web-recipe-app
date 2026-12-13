package com.cajkaisinovi.recipes.event;

import com.cajkaisinovi.recipes.dto.NotificationDto;

public record NotificationCreatedEvent(
        String recipientUsername,
        NotificationDto notification) {
}
