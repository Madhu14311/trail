package com.blisssierra.hrms.dto;

import java.time.LocalDateTime;

public class NotificationResponseDto {

    private Long id;
    private String title;
    private String messageText;
    private String notificationType;
    private String targetScreen;
    private String targetReference;
    private Boolean isRead;
    private LocalDateTime createdAt;

    public NotificationResponseDto() {
    }

    public NotificationResponseDto(
            Long id,
            String title,
            String messageText,
            String notificationType,
            String targetScreen,
            String targetReference,
            Boolean isRead,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.title = title;
        this.messageText = messageText;
        this.notificationType = notificationType;
        this.targetScreen = targetScreen;
        this.targetReference = targetReference;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getMessageText() {
        return messageText;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public String getTargetScreen() {
        return targetScreen;
    }

    public String getTargetReference() {
        return targetReference;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public void setTargetScreen(String targetScreen) {
        this.targetScreen = targetScreen;
    }

    public void setTargetReference(String targetReference) {
        this.targetReference = targetReference;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
