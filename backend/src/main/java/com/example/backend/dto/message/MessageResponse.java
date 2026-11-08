package com.example.backend.dto.message;

import java.time.LocalDateTime;

import com.example.backend.model.Message;
import com.example.backend.model.MessageRole;

public class MessageResponse {
    public MessageResponse(Message message) {
        this.id = message.getId();
        this.content = message.getContent();
        this.role = message.getRole();
        this.model = message.getModel();
        this.createdAt = message.getCreatedAt();
    }

    private Long id;
    private String content;
    private MessageRole role;
    private String model;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public MessageRole getRole() {
        return role;
    }

    public String getModel() {
        return model;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
