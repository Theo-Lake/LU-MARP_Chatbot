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
import com.example.backend.dto.LLMproxy.LLMproxyResponse;
import com.example.backend.model.ProxyMessage;
import com.example.backend.client.LLmProxyClient;

@RestController
@RequestMapping("/api/chats/{chatId}/messages")
public class MessageController {

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final LLmProxyClient llmProxyClient;

    public MessageController(
            MessageRepository messageRepository,
            ChatRepository chatRepository,
            LLmProxyClient llmProxyClient) {
        this.messageRepository = messageRepository;
        this.chatRepository = chatRepository;
        this.llmProxyClient = llmProxyClient;
    }

    @GetMapping
    public ResponseEntity<List<MessageResponse>> getAllMessages(@PathVariable Long chatId) {
        return ResponseEntity.ok(
                messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)
                        .stream()
                        .map(message -> new MessageResponse(message))
                        .toList());
    }

    @PostMapping
    public ResponseEntity<List<MessageResponse>> createMessage(
            @PathVariable Long chatId,
            @RequestBody CreateMessageRequest request) {
        // TODO add this to services
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found!"));
        Message messageUser = messageRepository
                .save(new Message(request.getContent(), chat, MessageRole.user, request.getModel()));

        // TODO add this to services
        List<Message> history = messageRepository.findByChatIdOrderByCreatedAtAsc(chatId);
        List<ProxyMessage> proxyMessages = new ArrayList<>();

        // Making the proxyMessage list from the message model (message model has
        // additional variables that aren't needed by the llm)
        for (Message m : history) {
            ProxyMessage pm = new ProxyMessage();
            pm.setRole(m.getRole());
            pm.setContent(m.getContent());
            proxyMessages.add(pm);
        }
        // TODO we must make a button to reset context, and also for context to be reset after n messages
        // instead of just creating a new data type and adding a new data structure,
        // cost is time and space complexity. Of course in this s

        CreateLLMproxyRequest proxyRequest = new CreateLLMproxyRequest();
        proxyRequest.setMessages(proxyMessages);
        proxyRequest.setModel(request.getModel());
        LLMproxyResponse response = llmProxyClient.generate(proxyRequest);
        Message messageAssistant = messageRepository
                .save(new Message(response.getContent(), chat, MessageRole.assistant, response.getModel()));

        // TODO add all these to services and call

        return ResponseEntity
                .status(201)
                .body(List.of(new MessageResponse(messageUser), new MessageResponse(messageAssistant)));
    }

}
