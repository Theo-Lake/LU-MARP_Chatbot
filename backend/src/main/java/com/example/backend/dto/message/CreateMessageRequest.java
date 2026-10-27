package com.example.backend.dto.message;

import java.time.LocalDateTime;

import com.example.backend.model.MessageRole;

public class CreateMessageRequest {
    private String content;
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

}
