package com.example.backend.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.client.LLmProxyClient;
import com.example.backend.client.RetrievalClient;
import com.example.backend.dto.LLMproxy.CreateLLMproxyRequest;
import com.example.backend.dto.LLMproxy.LLMproxyResponse;
import com.example.backend.dto.message.CreateMessageRequest;
import com.example.backend.dto.message.MessageResponse;
import com.example.backend.dto.retrieval.CreateSearchRequest;
import com.example.backend.model.Chat;
import com.example.backend.model.Message;
import com.example.backend.model.MessageRole;
import com.example.backend.model.ProxyMessage;
import com.example.backend.repository.ChatRepository;
import com.example.backend.repository.MessageRepository;
import com.example.backend.dto.retrieval.SearchResult;
import com.example.backend.dto.retrieval.SearchResponse;

@Service
public class MessageService {

    private static final Logger log = LoggerFactory.getLogger(MessageService.class);

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final LLmProxyClient llmProxyClient;
    private final RetrievalClient retrievalClient;

    public MessageService(MessageRepository messageRepository, ChatRepository chatRepository,
            LLmProxyClient llmProxyClient, RetrievalClient retrievalClient) {
        this.messageRepository = messageRepository;
        this.chatRepository = chatRepository;
        this.llmProxyClient = llmProxyClient;
        this.retrievalClient = retrievalClient;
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

        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found!"));
        Message messageUser = messageRepository
                .save(new Message(request.getContent(), chat, MessageRole.user, request.getModel()));

        List<SearchResult> results;
        try {
            SearchResponse searchResponse = retrievalClient.search(new CreateSearchRequest(request.getContent(), 5));
            results = searchResponse.getResults();
        } catch (RestClientException e) {
            log.warn("Retrieval failed, answering without MARP context: {}", e.getMessage());
            results = List.of();
        }

        List<Message> history = messageRepository.findByChatIdOrderByCreatedAtAsc(chatId);
        List<ProxyMessage> proxyMessages = new ArrayList<>();

        if (results != null && !results.isEmpty()) {
            StringBuilder context = new StringBuilder();
            for (SearchResult r : results) {
                context.append("[")
                        .append(r.getTitle())
                        .append(", p.")
                        .append(r.getPageNumber())
                        .append(", ")
                        .append(r.getUrl())
                        .append("] ")
                        .append(r.getText())
                        .append("\n\n");
            }

            // TODO make this dynamic in the future
            ProxyMessage systemMessage = new ProxyMessage();
            systemMessage.setRole(MessageRole.system);
            systemMessage.setContent(
                    "Answer the question using only the MARP passages below. "
                            + "Cite the title, page number and link for each fact, in the form [Title, p.N, URL]. "
                            + "If the answer is not in the passages, say you could not find it in MARP.\n\n"
                            + context);
            proxyMessages.add(systemMessage);
        }

        // Making the proxyMessage list from the message model (message model has
        // additional variables that aren't neede
        for (Message m : history) {
            ProxyMessage pm = new ProxyMessage();
            pm.setRole(m.getRole());
            pm.setContent(m.getContent());
            proxyMessages.add(pm);
        }
        // TODO we must make a button to reset context, and also for context to be reset
        // after n messages
        // instead of just creating a new data type and adding a new data structure,
        // cost is time and space complexity. Of course in this s

        CreateLLMproxyRequest proxyRequest = new CreateLLMproxyRequest();
        proxyRequest.setMessages(proxyMessages);
        proxyRequest.setModel(request.getModel());
        LLMproxyResponse response = llmProxyClient.generate(proxyRequest);
        log.info("Chat {}: {} chunks retrieved, answered by {}", chatId, results == null ? 0 : results.size(), response.getModel());
        Message messageAssistant = messageRepository
                .save(new Message(response.getContent(), chat, MessageRole.assistant, response.getModel()));

        return List.of(new MessageResponse(messageUser), new MessageResponse(messageAssistant));
    }

}
