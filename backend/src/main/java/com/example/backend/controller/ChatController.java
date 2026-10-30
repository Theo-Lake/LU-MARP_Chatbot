package com.example.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.dto.chat.ChatResponse;
import com.example.backend.dto.chat.CreateChatRequest;
import com.example.backend.model.Chat;
import com.example.backend.repository.ChatRepository;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ChatRepository chatRepository;

    public ChatController(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    @GetMapping
    public ResponseEntity<List<ChatResponse>> getAllChats() {
        return ResponseEntity.ok(
                chatRepository.findAll()
                        .stream()
                        .map(chat -> new ChatResponse(chat))
                        .toList());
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
        Chat chat = chatRepository.save(new Chat(request.getTitle()));

        return ResponseEntity
                .status(201)
                .body(new ChatResponse(chat));
    }
}
