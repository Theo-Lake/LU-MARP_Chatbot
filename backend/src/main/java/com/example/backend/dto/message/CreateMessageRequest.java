package com.example.backend.dto.message;

import com.example.backend.model.MessageRole;

public class CreateMessageRequest {
    private String content;
    private MessageRole role;
    private String model;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public MessageRole getRole() {
        return role;
    }

    public void setRole(MessageRole role) {
        this.role = role;
    }

}
