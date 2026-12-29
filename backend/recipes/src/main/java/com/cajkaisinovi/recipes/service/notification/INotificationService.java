package com.cajkaisinovi.recipes.service.notification;

import com.cajkaisinovi.recipes.domain.NotificationType;
import com.cajkaisinovi.recipes.dto.notification.NotificationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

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

    NotificationDto createNotificationInCurrentTransaction(
            Long recipientId,
            NotificationType type,
            String title,
            String message,
            String targetUrl,
            String eventKey);

    Page<NotificationDto> findMyNotifications(Long recipientId, Pageable pageable);

    Optional<NotificationDto> updateReadStatus(Long notificationId, Long recipientId, boolean read);
}
