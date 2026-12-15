package com.example.backend.service;

import com.example.backend.dto.chat.ChatResponse;
import com.example.backend.dto.chat.CreateChatRequest;
import com.example.backend.model.Chat;
import com.example.backend.repository.ChatRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChatService {
  private final ChatRepository chatRepository;

  public ChatService(ChatRepository chatRepository) {
    this.chatRepository = chatRepository;
  }

  public List<ChatResponse> getAllChats() {
    return chatRepository.findAll().stream().map(chat -> new ChatResponse(chat)).toList();
  }

  public Chat saveChat(CreateChatRequest request) {
    return chatRepository.save(new Chat(request.getTitle()));
  }

  public ChatResponse getChatById(Long id) {
    return chatRepository.findById(id).map(ChatResponse::new).orElseThrow(() -> notFound());
  }

  public void deleteChatById(Long id) {
    chatRepository.findById(id).orElseThrow(() -> notFound());
    chatRepository.deleteById(id);
  }

  public ChatResponse updateChatById(Long id, CreateChatRequest request) {
    Chat chat = chatRepository.findById(id).orElseThrow(() -> notFound());

    chat.setTitle(request.getTitle());
    return new ChatResponse(chatRepository.save(chat));
  }

  // Spring turns this into a 404 response, like MessageService does for a missing chat.
  private static ResponseStatusException notFound() {
    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found!");
  }
}
