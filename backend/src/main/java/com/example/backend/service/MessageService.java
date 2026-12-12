package com.example.backend.service;

import com.example.backend.client.LLmProxyClient;
import com.example.backend.client.RetrievalClient;
import com.example.backend.dto.LLMproxy.CreateCouncilRequest;
import com.example.backend.dto.LLMproxy.CreateLLMproxyRequest;
import com.example.backend.dto.LLMproxy.LLMproxyResponse;
import com.example.backend.dto.message.CreateMessageRequest;
import com.example.backend.dto.message.MessageResponse;
import com.example.backend.dto.retrieval.CreateSearchRequest;
import com.example.backend.dto.retrieval.SearchResponse;
import com.example.backend.dto.retrieval.SearchResult;
import com.example.backend.model.Chat;
import com.example.backend.model.Message;
import com.example.backend.model.MessageRole;
import com.example.backend.model.ProxyMessage;
import com.example.backend.repository.ChatRepository;
import com.example.backend.repository.MessageRepository;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MessageService {

  private static final Logger log = LoggerFactory.getLogger(MessageService.class);

  private final MessageRepository messageRepository;
  private final ChatRepository chatRepository;
  private final LLmProxyClient llmProxyClient;
  private final RetrievalClient retrievalClient;

  public MessageService(
      MessageRepository messageRepository,
      ChatRepository chatRepository,
      LLmProxyClient llmProxyClient,
      RetrievalClient retrievalClient) {
    this.messageRepository = messageRepository;
    this.chatRepository = chatRepository;
    this.llmProxyClient = llmProxyClient;
    this.retrievalClient = retrievalClient;
  }

  public List<MessageResponse> getAllMessages(long chatId) {

    chatRepository
        .findById(chatId)
        .orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found!")); // returns 404

    return messageRepository.findByChatIdOrderByCreatedAtAsc(chatId).stream()
        .map(message -> new MessageResponse(message))
        .toList();
  }

  public List<MessageResponse> createMessage(Long chatId, CreateMessageRequest request) {

    Chat chat =
        chatRepository
            .findById(chatId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found!"));
    boolean isFirstMessage = messageRepository.findByChatIdOrderByCreatedAtAsc(chatId).isEmpty();
    Message messageUser =
        messageRepository.save(
            new Message(request.getContent(), chat, MessageRole.user, request.getModel()));

    List<ProxyMessage> proxyMessages = buildPrompt(chatId, request.getContent());

    CreateLLMproxyRequest proxyRequest = new CreateLLMproxyRequest();
    proxyRequest.setMessages(proxyMessages);
    proxyRequest.setModel(request.getModel());
    LLMproxyResponse response = llmProxyClient.generate(proxyRequest);
    log.info("Chat {}: answered by {}", chatId, response.getModel());
    Message messageAssistant =
        messageRepository.save(
            new Message(response.getContent(), chat, MessageRole.assistant, response.getModel()));

    if (isFirstMessage) {
      generateTitle(chat, request.getContent(), request.getModel());
    }

    return List.of(new MessageResponse(messageUser), new MessageResponse(messageAssistant));
  }

  // Asks 2 models the same question. The llm-proxy judge puts the better answer first.
  // Both are saved: the judge's choice is shown, the other one is kept for the user to view.
  public List<MessageResponse> askCouncil(Long chatId, CreateMessageRequest request) {

    List<String> models = request.getModels();
    if (models == null || models.isEmpty() || models.size() > 2) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Choose 1 or 2 models for the council");
    }

    Chat chat =
        chatRepository
            .findById(chatId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found!"));
    boolean isFirstMessage = messageRepository.findByChatIdOrderByCreatedAtAsc(chatId).isEmpty();
    Message messageUser =
        messageRepository.save(new Message(request.getContent(), chat, MessageRole.user, null));

    CreateCouncilRequest councilRequest = new CreateCouncilRequest();
    councilRequest.setMessages(buildPrompt(chatId, request.getContent()));
    councilRequest.setModels(models);
    List<LLMproxyResponse> answers = llmProxyClient.generateCouncil(councilRequest);

    // Saving judges chosen answer
    Message judgeChoice =
        new Message(
            answers.get(0).getContent(), chat, MessageRole.assistant, answers.get(0).getModel());
    judgeChoice.setJudgesChoice(true);
    judgeChoice = messageRepository.save(judgeChoice);

    List<MessageResponse> result = new ArrayList<>();
    result.add(new MessageResponse(messageUser));
    result.add(new MessageResponse(judgeChoice));

    if (answers.size() > 1) {
      Message judgeChoice2 =
          new Message(
              answers.get(1).getContent(), chat, MessageRole.assistant, answers.get(1).getModel());
      judgeChoice2.setJudgesChoice(false); // THIS IS NOT WHAT THE JUDGE CHOSE!
      judgeChoice2 = messageRepository.save(judgeChoice2);
      result.add(new MessageResponse(judgeChoice2));
    }

    log.info("Chat {}: council of {} models answered", chatId, answers.size());

    if (isFirstMessage) {
      generateTitle(chat, request.getContent(), models.get(0));
    }

    return result;
  }

  private void generateTitle(Chat chat, String question, String model) {
    ProxyMessage instruction = new ProxyMessage();
    instruction.setRole(MessageRole.system);
    instruction.setContent(
        "Write a short title in few words that describes the question asked by the user below. Reply with only the title, without any quotes or full stop.");

    ProxyMessage userQuestion = new ProxyMessage();
    userQuestion.setRole(MessageRole.user);
    userQuestion.setContent(question);

    CreateLLMproxyRequest titleRequest = new CreateLLMproxyRequest();
    titleRequest.setMessages(List.of(instruction, userQuestion));
    titleRequest.setModel(model);

    String title;
    try {
      LLMproxyResponse response = llmProxyClient.generate(titleRequest);
      title = response.getContent();
    } catch (RestClientException e) {
      log.warn("Title generation failed, using the question instead: {}", e.getMessage());
      title = question;
    }

    if (title == null || title.isBlank()) {
      title = question;
    }
    title = title.replace("\"", "").trim();
    if (title.length() > 50) {
      title = title.substring(0, 50).trim();
    }

    chat.setTitle(title);
    chatRepository.save(chat);
    log.info("Chat {}: titled '{}'", chat.getId(), title);
  }

  // Shared by createMessage and askCouncil: retrieval + system prompt + chat history.
  private List<ProxyMessage> buildPrompt(Long chatId, String question) {

    List<SearchResult> results;
    try {
      SearchResponse searchResponse = retrievalClient.search(new CreateSearchRequest(question, 5));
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
        context
            .append("[")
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
      if (Boolean.FALSE.equals(m.getJudgesChoice())) {
        continue; // council answer that wasn't chosen isn't send to llm.
      }
      ProxyMessage pm = new ProxyMessage();
      pm.setRole(m.getRole());
      pm.setContent(m.getContent());
      proxyMessages.add(pm);
    }
    // TODO we must make a button to reset context, and also for context to be reset
    // after n messages
    // instead of just creating a new data type and adding a new data structure,
    // cost is time and space complexity. Of course in this s

    log.info("Chat {}: {} chunks retrieved", chatId, results == null ? 0 : results.size());
    return proxyMessages;
  }
}
