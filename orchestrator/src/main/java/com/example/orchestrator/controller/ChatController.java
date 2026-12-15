package com.example.orchestrator.controller;

import com.example.orchestrator.dto.chat.ChatResponse;
import com.example.orchestrator.dto.chat.CreateChatRequest;
import com.example.orchestrator.model.Chat;
import com.example.orchestrator.service.ChatService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

  private final ChatService chatService;

  public ChatController(ChatService chatService) {
    this.chatService = chatService;
  }

  @GetMapping
  public ResponseEntity<List<ChatResponse>> getAllChats() {
    return ResponseEntity.ok(chatService.getAllChats());
  }

  @GetMapping("/{id}")
  public ChatResponse getChatById(@PathVariable Long id) {
    return chatService.getChatById(id);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteChatById(@PathVariable Long id) {
    chatService.deleteChatById(id);
    return ResponseEntity.noContent().build();
  }

  @PutMapping("/{id}")
  public ResponseEntity<ChatResponse> updateChatById(
      @PathVariable Long id, @RequestBody CreateChatRequest request) {
    return ResponseEntity.ok(chatService.updateChatById(id, request));
  }

  @PostMapping
  public ResponseEntity<ChatResponse> createChat(@RequestBody CreateChatRequest request) {
    Chat chat = chatService.saveChat(request);

    return ResponseEntity.status(201).body(new ChatResponse(chat));
  }
}
