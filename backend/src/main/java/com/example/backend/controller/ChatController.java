package com.example.backend.controller;

import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backend.dto.chat.ChatResponse;
import com.example.backend.dto.chat.CreateChatRequest;
import com.example.backend.model.Chat;
import com.example.backend.repository.ChatRepository;

@RestController 
@RequestMapping ("/api/chats")
public class ChatController {
    
    private final ChatRepository chatRepository;

    public ChatController (ChatRepository chatRepository) {this.chatRepository = chatRepository;}

    @PostMapping 
    public ResponseEntity<ChatResponse> createChat (@RequestBody CreateChatRequest request) {
        Chat chat = chatRepository.save(new Chat(request.getTitle()));

        return ResponseEntity
            .status(201)
            .body(new ChatResponse(chat));
    }
}
