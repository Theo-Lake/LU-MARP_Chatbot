package com.example.backend.service;

import org.springframework.stereotype.Service;
import java.util.List;
import com.example.backend.dto.chat.ChatResponse;
import com.example.backend.dto.chat.CreateChatRequest;
import com.example.backend.repository.ChatRepository;

import com.example.backend.model.Chat;

@Service
public class ChatService {
    private final ChatRepository chatRepository;

    public ChatService(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    public List<ChatResponse> getAllChats() {
        return chatRepository.findAll()
                .stream()
                .map(chat -> new ChatResponse(chat))
                .toList();
    }

    public Chat saveChat(CreateChatRequest request) {
        return chatRepository.save(new Chat(request.getTitle()));
    }
}
