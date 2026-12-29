package com.cajkaisinovi.recipes.dto.notification;

import com.cajkaisinovi.recipes.domain.NotificationType;
import com.cajkaisinovi.recipes.domain.Notification;

import java.time.LocalDateTime;

public class NotificationDto {
    private final Long id;
    private final Long recipientId;
    private final NotificationType type;
    private final String title;
    private final String message;
    private final String targetUrl;
    private final boolean read;
    private final LocalDateTime createdAt;

    public NotificationDto(Notification notification) {
        this.id = notification.getId();
        this.recipientId = notification.getRecipient().getId();
        this.type = notification.getType();
        this.title = notification.getTitle();
        this.message = notification.getMessage();
        this.targetUrl = notification.getTargetUrl();
        this.read = notification.isRead();
        this.createdAt = notification.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public NotificationType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getTargetUrl() {
        return targetUrl;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
