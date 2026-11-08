package com.example.backend.dto.chat;

import com.example.backend.model.Chat;

public class ChatResponse {

    public ChatResponse(Chat chat) {
        this.id = chat.getId();
        this.title = chat.getTitle();
    }

    private Long id;
    private String title;

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

}