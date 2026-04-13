package com.blisssierra.hrms.dto;

 
import java.time.LocalDateTime;

public class MessageResponseDto {
    private Long id;
    private String employeeId;
    private String recipientName;
    private String messageText;
    private LocalDateTime createdAt;

    public MessageResponseDto() {}

    public MessageResponseDto(Long id, String employeeId, String recipientName, String messageText, LocalDateTime createdAt) {
        this.id = id;
        this.employeeId = employeeId;
        this.recipientName = recipientName;
        this.messageText = messageText;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getMessageText() {
        return messageText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
