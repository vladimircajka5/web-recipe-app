package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.domain.NotificationType;
import com.cajkaisinovi.recipes.dto.NotificationDto;

public interface INotificationService {


     // creates a notification for the specified recipient
     // if the recipient already has a notification with the same event key,
     // returns the existing notification without changing it
    NotificationDto createNotification(
            Long recipientId,
            NotificationType type,
            String title,
            String message,
            String targetUrl,
            String eventKey);
}
