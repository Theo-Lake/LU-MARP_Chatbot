package com.example.backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.client.LLmProxyClient;
import com.example.backend.dto.LLMproxy.CreateLLMproxyRequest;
import com.example.backend.dto.LLMproxy.LLMproxyResponse;
import com.example.backend.dto.message.CreateMessageRequest;
import com.example.backend.dto.message.MessageResponse;
import com.example.backend.model.Chat;
import com.example.backend.model.Message;
import com.example.backend.model.MessageRole;
import com.example.backend.model.ProxyMessage;
import com.example.backend.repository.ChatRepository;
import com.example.backend.repository.MessageRepository;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final LLmProxyClient llmProxyClient;

    public MessageService(MessageRepository messageRepository, ChatRepository chatRepository,
            LLmProxyClient llmProxyClient) {
        this.messageRepository = messageRepository;
        this.chatRepository = chatRepository;
        this.llmProxyClient = llmProxyClient;
    }

    public List<MessageResponse> getAllMessages(long chatId) {

        chatRepository.findById(chatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found!")); // returns 404

        return messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)
                .stream()
                .map(message -> new MessageResponse(message))
                .toList();
    }

    public List<MessageResponse> createMessage(Long chatId, CreateMessageRequest request) {

        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found!"));
        Message messageUser = messageRepository
                .save(new Message(request.getContent(), chat, MessageRole.user, request.getModel()));

        List<Message> history = messageRepository.findByChatIdOrderByCreatedAtAsc(chatId);
        List<ProxyMessage> proxyMessages = new ArrayList<>();

        // Making the proxyMessage list from the message model (message model has
        // additional variables that aren't neede
        for (Message m : history) {
            ProxyMessage pm = new ProxyMessage();
            pm.setRole(m.getRole());
            //
            pm.setContent(m.getContent());

        }
        // TODO we must make a button to reset context, and also for context to be reset
        // after n messages
        // instead of just creating a new data type and adding a new data structure,
        // cost is time and space complexity. Of course in this s

        CreateLLMproxyRequest proxyRequest = new CreateLLMproxyRequest();
        proxyRequest.setMessages(proxyMessages);
        proxyRequest.setModel(request.getModel());
        LLMproxyResponse response = llmProxyClient.generate(proxyRequest);
        Message messageAssistant = messageRepository
                .save(new Message(response.getContent(), chat, MessageRole.assistant, response.getModel()));

        return List.of(new MessageResponse(messageUser), new MessageResponse(messageAssistant));
    }

}
