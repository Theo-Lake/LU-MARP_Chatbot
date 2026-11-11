package com.example.backend.service;

import org.springframework.stereotype.Service;
import java.util.List;
import com.example.backend.dto.chat.ChatResponse;
import com.example.backend.dto.chat.CreateChatRequest;
import com.example.backend.repository.ChatRepository;
import com.example.backend.repository.MessageRepository;

import com.example.backend.model.Chat;

@Service
public class ChatService {
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;

    public ChatService(ChatRepository chatRepository, MessageRepository messageRepository) {
        this.chatRepository = chatRepository;
        this.messageRepository = messageRepository;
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
    
    public ChatResponse getChatById(Long id) {
        return chatRepository.findById(id)
                .map(ChatResponse::new)
                .orElseThrow(() -> new RuntimeException("Chat not found!"));
    }
    
    public void deleteChatById(Long id) {
        chatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chat not found!"));

        messageRepository.deleteByChatId(id);
        chatRepository.deleteById(id);
    }

    public ChatResponse updateChatById(Long id, CreateChatRequest request) {
        Chat chat = chatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chat not found!"));

        chat.setTitle(request.getTitle());
        return new ChatResponse(chatRepository.save(chat));
    }
    
}
