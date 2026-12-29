package com.cajkaisinovi.recipes.service.notification.impl;

import com.cajkaisinovi.recipes.domain.Notification;
import com.cajkaisinovi.recipes.domain.NotificationType;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.notification.NotificationDto;
import com.cajkaisinovi.recipes.event.NotificationCreatedEvent;
import com.cajkaisinovi.recipes.repository.notification.NotificationRepository;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import com.cajkaisinovi.recipes.service.notification.INotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.Optional;

@Service
public class NotificationServiceImpl implements INotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public NotificationDto createNotification(
            Long recipientId,
            NotificationType type,
            String title,
            String message,
            String targetUrl,
            String eventKey) {

        return persistNotification(recipientId, type, title, message, targetUrl, eventKey);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public NotificationDto createNotificationInCurrentTransaction(
            Long recipientId,
            NotificationType type,
            String title,
            String message,
            String targetUrl,
            String eventKey) {

        return persistNotification(recipientId, type, title, message, targetUrl, eventKey);
    }

    private NotificationDto persistNotification(
            Long recipientId,
            NotificationType type,
            String title,
            String message,
            String targetUrl,
            String eventKey) {

        if (recipientId == null || recipientId <= 0) {
            throw new IllegalArgumentException("A valid recipient ID is required.");
        }

        if (type == null) {
            throw new IllegalArgumentException("Notification type is required.");
        }

        String normalizedTitle = requiredText(title, 255, "Title");
        String normalizedMessage = requiredText(message, 2000, "Message");
        String normalizedTargetUrl = requiredText(targetUrl, 512, "Target URL");
        String normalizedEventKey = requiredText(eventKey, 255, "Event key");

        validateTargetUrl(normalizedTargetUrl);

        User recipient = userRepository
                .findByIdForNotification(recipientId)
                .orElseThrow(() -> new IllegalArgumentException("Notification recipient was not found."));

        Optional<Notification> existing = notificationRepository.findByRecipient_IdAndEventKey(recipientId, normalizedEventKey);

        if (existing.isPresent()) {
            return toDto(existing.get());
        }

        Notification notification = new Notification(recipient, type, normalizedTitle, normalizedMessage, normalizedTargetUrl, normalizedEventKey);

        Notification saved = notificationRepository.saveAndFlush(notification);

        NotificationDto response = toDto(saved);

        eventPublisher.publishEvent(new NotificationCreatedEvent(recipient.getUsername(), response));

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDto> findMyNotifications(Long recipientId, Pageable pageable) {

        return notificationRepository.findByRecipient_Id(recipientId, pageable).map(this::toDto);
    }


    @Override
    @Transactional
    public Optional<NotificationDto> updateReadStatus(Long notificationId, Long recipientId, boolean read) {
        int updated = notificationRepository.updateReadForRecipient(notificationId, recipientId, read);

        if (updated == 0) {
            return Optional.empty();
        }

        return notificationRepository
                .findByIdAndRecipient_Id(notificationId, recipientId)
                .map(this::toDto);
    }


    private NotificationDto toDto(Notification notification) {
        return new NotificationDto(
                notification.getId(),
                notification.getRecipient().getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getTargetUrl(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }

    private String requiredText(String value, int maxLength, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }

        String normalized = value.strip();

        if (normalized.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " must not exceed " + maxLength + " characters.");
        }

        return normalized;
    }

    private void validateTargetUrl(String targetUrl) {
        URI uri = URI.create(targetUrl);

        if (!targetUrl.startsWith("/")
                || targetUrl.startsWith("//")
                || targetUrl.contains("\\")
                || uri.isAbsolute()
                || uri.getRawAuthority() != null) {

            throw new IllegalArgumentException("Target URL must be an internal application route.");
        }
    }
}