package com.example.backend.dto.LLMproxy;

import java.util.List;
import com.example.backend.model.ProxyMessage;

public class CreateLLMproxyRequest {

    private List<ProxyMessage> messages;
    private String model;

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<ProxyMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ProxyMessage> messages) {
        this.messages = messages;
    }

}
