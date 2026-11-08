package com.example.backend.dto.LLMproxy;

public class LLMproxyResponse {
    public LLMproxyResponse() {
    }

    private String model;
    private String content;

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
