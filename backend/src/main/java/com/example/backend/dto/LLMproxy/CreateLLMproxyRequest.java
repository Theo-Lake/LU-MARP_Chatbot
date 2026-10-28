package com.example.backend.dto.LLMproxy;

import com.example.backend.model.MessageRole;
import java.util.List;

public class CreateLLMproxyRequest {
    public static class ProxyMessage {
        private MessageRole role;
        private String content;

        public MessageRole getRole() {
            return role;
        }

        public void setRole(MessageRole role) {
            this.role = role;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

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
