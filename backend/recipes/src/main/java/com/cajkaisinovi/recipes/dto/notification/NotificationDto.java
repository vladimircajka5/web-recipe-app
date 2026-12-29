package com.cajkaisinovi.recipes.dto.notification;

import com.cajkaisinovi.recipes.domain.NotificationType;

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

    public NotificationDto(Long id, Long recipientId, NotificationType type, String title, String message, String targetUrl, boolean read, LocalDateTime createdAt) {
        this.id = id;
        this.recipientId = recipientId;
        this.type = type;
        this.title = title;
        this.message = message;
        this.targetUrl = targetUrl;
        this.read = read;
        this.createdAt = createdAt;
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
