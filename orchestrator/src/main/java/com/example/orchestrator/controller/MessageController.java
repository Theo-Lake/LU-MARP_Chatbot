package com.example.orchestrator.controller;

import com.example.orchestrator.dto.message.CreateMessageRequest;
import com.example.orchestrator.dto.message.MessageResponse;
import com.example.orchestrator.service.MessageService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chats/{chatId}/messages")
public class MessageController {

  private final MessageService messageService;

  public MessageController(MessageService messageService) {
    this.messageService = messageService;
  }

  @GetMapping
  public ResponseEntity<List<MessageResponse>> getAllMessages(@PathVariable Long chatId) {
    return ResponseEntity.<List<MessageResponse>>ok(messageService.getAllMessages(chatId));
  }

  @PostMapping
  public ResponseEntity<List<MessageResponse>> createMessage(
      @PathVariable Long chatId, @RequestBody CreateMessageRequest request) {

    List<MessageResponse> responses = messageService.createMessage(chatId, request);

    return ResponseEntity.status(201).body(responses);
  }

  @PostMapping("/council")
  public ResponseEntity<List<MessageResponse>> askCouncil(
      @PathVariable Long chatId, @RequestBody CreateMessageRequest request) {

    List<MessageResponse> answers = messageService.askCouncil(chatId, request);

    return ResponseEntity.status(201).body(answers);
  }
}
