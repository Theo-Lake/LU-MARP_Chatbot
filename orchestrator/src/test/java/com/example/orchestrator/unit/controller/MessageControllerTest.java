package com.example.orchestrator.unit.controller;

import static com.example.orchestrator.unit.support.TestData.chat;
import static com.example.orchestrator.unit.support.TestData.message;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.orchestrator.controller.MessageController;
import com.example.orchestrator.dto.message.CreateMessageRequest;
import com.example.orchestrator.dto.message.MessageResponse;
import com.example.orchestrator.model.Chat;
import com.example.orchestrator.model.Message;
import com.example.orchestrator.model.MessageRole;
import com.example.orchestrator.service.MessageService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(MessageController.class)
public class MessageControllerTest {

  private static final long CHAT_ID = 1;

  @Autowired private MockMvc mockMvc;
  @MockitoBean private MessageService messageService;

  @Test
  void createMessage_validRequest_returns201WithQuestionAndAnswer() throws Exception {
    // ARRANGE: the fake service returns the user's question + the LLM's answer
    Chat testChat = chat();
    when(messageService.createMessage(eq(CHAT_ID), any(CreateMessageRequest.class)))
        .thenReturn(
            List.of(
                new MessageResponse(message("How late can I submit?", testChat, MessageRole.user)),
                new MessageResponse(message("Up to 5 days.", testChat, MessageRole.assistant))));

    // ACT: POST /api/chats/1/messages with the question as JSON
    mockMvc
        .perform(
            post("/api/chats/{chatId}/messages", CHAT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\": \"How late can I submit?\", \"model\": \"test-model\"}"))

        // ASSERT: 201, and the response is a list of 2 messages in the right order
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].role").value("user"))
        .andExpect(jsonPath("$[1].content").value("Up to 5 days."));
  }

  @Test
  void getAllMessages_chatDoesntExist_returns404() throws Exception {
    when(messageService.getAllMessages(CHAT_ID))
        .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

    mockMvc.perform(get("/api/chats/{chatId}/messages", CHAT_ID)).andExpect(status().isNotFound());
  }

  @Test
  void askCouncil_twoModels_returns201WithJudgesChoiceFirst() throws Exception {
    // ARRANGE: the fake service returns the question, the judge's choice, then the other answer
    Chat testChat = chat();
    Message judgesChoice = message("Answer A", testChat, MessageRole.assistant);
    judgesChoice.setJudgesChoice(true);
    Message otherAnswer = message("Answer B", testChat, MessageRole.assistant);
    otherAnswer.setJudgesChoice(false);
    when(messageService.askCouncil(eq(CHAT_ID), any(CreateMessageRequest.class)))
        .thenReturn(
            List.of(
                new MessageResponse(message("How late can I submit?", testChat, MessageRole.user)),
                new MessageResponse(judgesChoice),
                new MessageResponse(otherAnswer)));

    // ACT: POST /api/chats/1/messages/council with the question and the 2 models
    mockMvc
        .perform(
            post("/api/chats/{chatId}/messages/council", CHAT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"content\": \"How late can I submit?\", \"models\": [\"model-a\", \"model-b\"]}"))

        // ASSERT: 201, and judgesChoice is in the JSON so the frontend can tell the answers apart
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.length()").value(3))
        .andExpect(jsonPath("$[0].role").value("user"))
        .andExpect(jsonPath("$[1].content").value("Answer A"))
        .andExpect(jsonPath("$[1].judgesChoice").value(true))
        .andExpect(jsonPath("$[2].content").value("Answer B"))
        .andExpect(jsonPath("$[2].judgesChoice").value(false));
  }
}
