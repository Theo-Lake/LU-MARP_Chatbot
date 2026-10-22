package com.example.backend.dto.message;

import java.time.LocalDateTime;

import com.example.backend.model.Message;
import com.example.backend.model.MessageRole;

public class MessageResponse {
 
    private Long id;
    private String content;
    private MessageRole role;
    private LocalDateTime createdAt;

    public MessageResponse (Message message) {
        this.id = message.getId();
        this.content = message.getContent();
        this.role = message.getRole();
        this.createdAt = message.getCreatedAt();
    }

    public Long getId () {return id;}
    public String getContent () {return content;}
    public MessageRole getRole () {return role;}
    public LocalDateTime getCreatedAt () {return createdAt;}

}
