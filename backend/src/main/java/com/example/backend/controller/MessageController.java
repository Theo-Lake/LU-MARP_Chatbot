package com.example.backend.controller;

import com.example.backend.repository.MessageRepository;

public class MessageController {
    private MessageRepository messageRepository;

    public MessageController(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

}
