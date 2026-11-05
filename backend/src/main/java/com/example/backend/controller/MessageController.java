package com.example.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.message.CreateMessageRequest;
import com.example.backend.dto.message.MessageResponse;
import com.example.backend.service.MessageService;

@RestController
@RequestMapping("/api/chats/{chatId}/messages")
// TODO probably must check if a chat exists to allow such endpoints to be
// called.
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // TODO Should this exist here? isnt like only chat supposed to be able to fetch
    // ALL messages?
    @GetMapping
    public ResponseEntity<List<MessageResponse>> getAllMessages(@PathVariable Long chatId) {
        return ResponseEntity.ok(
                messageService.getAllMessages(chatId));
    }

    @PostMapping
    public ResponseEntity<List<MessageResponse>> createMessage(
            @PathVariable Long chatId,
            @RequestBody CreateMessageRequest request) {

        List<MessageResponse> responses = messageService.createMessage(chatId, request);

        return ResponseEntity
                .status(201)
                .body(responses);
    }

}

//