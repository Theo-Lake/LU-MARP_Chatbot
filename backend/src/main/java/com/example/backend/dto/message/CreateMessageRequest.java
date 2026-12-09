package com.example.backend.dto.message;

import java.util.List;

import com.example.backend.model.MessageRole;

public class CreateMessageRequest {
    private String content;
    private MessageRole role;
    private String model;
    private List<String> models; // used by the council: the 2 models to compare

    public List<String> getModels() {
        return models;
    }

    public void setModels(List<String> models) {
        this.models = models;
    }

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
