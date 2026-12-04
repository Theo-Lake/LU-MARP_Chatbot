package com.example.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import com.example.backend.client.LLmProxyClient;
import com.example.backend.dto.LLMproxy.CreateLLMproxyRequest;
import com.example.backend.dto.chat.ChatResponse;
import com.example.backend.dto.chat.CreateChatRequest;
import com.example.backend.dto.chat.GenerateTitleRequest;
import com.example.backend.repository.ChatRepository;
import com.example.backend.repository.MessageRepository;

import com.example.backend.model.Chat;
import com.example.backend.model.Message;
import com.example.backend.model.MessageRole;
import com.example.backend.model.ProxyMessage;

@Service
public class ChatService {
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final LLmProxyClient llmProxyClient;

    public ChatService(ChatRepository chatRepository, MessageRepository messageRepository,
            LLmProxyClient llmProxyClient) {
        this.chatRepository = chatRepository;
        this.messageRepository = messageRepository;
        this.llmProxyClient = llmProxyClient;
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
    
    @Transactional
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

    // Asks the model for a short ChatGPT-style title based on the start of the conversation.
    public ChatResponse generateTitle(Long id, GenerateTitleRequest request) {
        Chat chat = chatRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found!"));

        List<Message> history = messageRepository.findByChatIdOrderByCreatedAtAsc(id);
        if (history.isEmpty()) {
            return new ChatResponse(chat);
        }

        // Use the first question and the first answer. If a reply failed, the history can start with
        // the same question several times, so don't just take the first two messages.
        List<Message> firstExchange = new ArrayList<>();
        history.stream().filter(m -> m.getRole() == MessageRole.user).findFirst().ifPresent(firstExchange::add);
        history.stream().filter(m -> m.getRole() == MessageRole.assistant).findFirst().ifPresent(firstExchange::add);

        StringBuilder conversation = new StringBuilder();
        for (Message m : firstExchange) {
            String content = m.getContent();
            if (content.length() > 1000) {
                content = content.substring(0, 1000);
            }
            conversation.append(m.getRole()).append(": ").append(content).append("\n\n");
        }

        ProxyMessage system = new ProxyMessage();
        system.setRole(MessageRole.system);
        system.setContent("You write titles for chat conversations. Reply with only a short title of 2 to 6 words "
                + "that summarises the user's topic. No quotes, no trailing punctuation, no explanation.");

        ProxyMessage user = new ProxyMessage();
        user.setRole(MessageRole.user);
        user.setContent("Write a title for this conversation:\n\n" + conversation);

        CreateLLMproxyRequest proxyRequest = new CreateLLMproxyRequest();
        proxyRequest.setMessages(List.of(system, user));
        proxyRequest.setModel(request.getModel());

        String title;
        try {
            title = cleanTitle(llmProxyClient.generate(proxyRequest).getContent());
        } catch (RestClientException e) {
            log.warn("Chat {}: title generation failed: {}", id, e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not generate a title");
        }

        if (title.isEmpty()) {
            return new ChatResponse(chat);
        }

        chat.setTitle(title);
        return new ChatResponse(chatRepository.save(chat));
    }

    private static String cleanTitle(String raw) {
        if (raw == null) {
            return "";
        }
        String title = raw.strip().lines().findFirst().orElse("")
                .replaceFirst("(?i)^title:\\s*", "")
                .replaceAll("[*#\"'`]", "")
                .replaceAll("[.!?:;,]+$", "")
                .strip();
        return title.length() > 60 ? title.substring(0, 60).strip() : title;
    }

}
