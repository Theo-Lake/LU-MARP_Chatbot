package com.example.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.dto.chat.ChatResponse;
import com.example.backend.dto.chat.CreateChatRequest;
import com.example.backend.model.Chat;
import com.example.backend.repository.ChatRepository;

import com.example.backend.service.ChatService;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public ResponseEntity<List<ChatResponse>> getAllChats() {
        return ResponseEntity.ok(
                chatService.getAllChats());
    }

    @GetMapping
    // public ChatResponse getChatById() {
    // }
    // TODO getChatById

    @DeleteMapping
    // TODO create delete chat

    @PutMapping
    // TODO create a PUT mapping to change title of the chat.

    @PostMapping
    public ResponseEntity<ChatResponse> createChat(@RequestBody CreateChatRequest request) {
        Chat chat = chatService.saveChat(request);

        return ResponseEntity
                .status(201)
                .body(new ChatResponse(chat));
    }
}
