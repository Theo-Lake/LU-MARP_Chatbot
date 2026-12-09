package com.example.backend.unit.controller;

import java.util.List;

import org.junit.jupiter.api.Test;

import static com.example.backend.unit.support.TestData.chat;
import static com.example.backend.unit.support.TestData.llmResponse;
import static com.example.backend.unit.support.TestData.message;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.example.backend.controller.MessageController;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.dto.message.CreateMessageRequest;
import com.example.backend.dto.message.MessageResponse;
import com.example.backend.model.Chat;
import com.example.backend.model.MessageRole;
import com.example.backend.service.MessageService;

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
            .thenReturn(List.of(
                new MessageResponse(message("How late can I submit?", testChat, MessageRole.user)),
                new MessageResponse(message("Up to 5 days.", testChat, MessageRole.assistant))
            ));

        // ACT: POST /api/chats/1/messages with the question as JSON
        mockMvc.perform(post("/api/chats/{chatId}/messages", CHAT_ID)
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

        mockMvc.perform(get("/api/chats/{chatId}/messages", CHAT_ID))
            .andExpect(status().isNotFound());
    }

    @Test
    void askCouncil_twoModels_returns200WithBothAnswers() throws Exception {
        when(messageService.askCouncil(eq(CHAT_ID), any(CreateMessageRequest.class)))
            .thenReturn(List.of(
                llmResponse("Answer A", "model-a"),
                llmResponse("Answer B", "model-b")
            ));

        mockMvc.perform(post("/api/chats/{chatId}/messages/council", CHAT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\": \"How late can I submit?\", \"models\": [\"model-a\", \"model-b\"]}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].content").value("Answer A"))
            .andExpect(jsonPath("$[0].model").value("model-a"))
            .andExpect(jsonPath("$[1].content").value("Answer B"))
            .andExpect(jsonPath("$[1].model").value("model-b"));
    }

    @Test
    void chooseCouncilAnswer_validAnswer_returns201WithSavedAnswer() throws Exception {
        when(messageService.chooseAnswer(eq(CHAT_ID), any(CreateMessageRequest.class)))
            .thenReturn(new MessageResponse(message("Answer A", chat(), MessageRole.assistant)));

        mockMvc.perform(post("/api/chats/{chatId}/messages/council/choose", CHAT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\": \"Answer A\", \"model\": \"model-a\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.content").value("Answer A"))
            .andExpect(jsonPath("$.role").value("assistant"));
    }

}