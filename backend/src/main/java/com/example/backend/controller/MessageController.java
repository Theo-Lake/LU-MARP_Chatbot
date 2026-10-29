package com.example.backend.controller;

import java.util.ArrayList;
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
import com.example.backend.model.Chat;
import com.example.backend.model.Message;
import com.example.backend.model.MessageRole;
import com.example.backend.repository.ChatRepository;
import com.example.backend.repository.MessageRepository;

import com.example.backend.dto.LLMproxy.CreateLLMproxyRequest;
import com.example.backend.model.ProxyMessage;

@RestController
@RequestMapping("/api/chats/{chatId}/messages")
public class MessageController {

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;

    public MessageController(
            MessageRepository messageRepository,
            ChatRepository chatRepository) {
        this.messageRepository = messageRepository;
        this.chatRepository = chatRepository;
    }

    @GetMapping
    public ResponseEntity<List<MessageResponse>> getAllMessages(@PathVariable Long chatId) {
        return ResponseEntity.ok(
                messageRepository.findByChatId(chatId)
                        .stream()
                        .map(message -> new MessageResponse(message))
                        .toList());
    }

    @PostMapping
    public ResponseEntity<MessageResponse> createMessage(
            @PathVariable Long chatId,
            @RequestBody CreateMessageRequest request) {
        // TODO add this to services
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found!"));
        Message message = messageRepository.save(new Message(request.getContent(), chat, MessageRole.user));

        // TODO add this to services
        List<Message> history = messageRepository.findByChatId(chatId);
        List<ProxyMessage> proxyMessages = new ArrayList<>();

        for (Message m : history) {
            ProxyMessage pm = new ProxyMessage();
            pm.setRole(m.getRole());
            pm.setContent(m.getContent());
            proxyMessages.add(pm);
        }

        CreateLLMproxyRequest proxyRequest = new CreateLLMproxyRequest();
        proxyRequest.setMessages(proxyMessages);
        proxyRequest.setModel(request.getModel());
        // TODO generate proxy request

        return ResponseEntity
                .status(201)
                .body(new MessageResponse(message));
    }

}
