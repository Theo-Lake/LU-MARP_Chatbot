package com.example.backend.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.dto.message.CreateMessageRequest;
import com.example.backend.dto.message.MessageResponse;
import com.example.backend.model.Chat;
import com.example.backend.model.MessageRole;
import com.example.backend.service.MessageService;
import static com.example.backend.support.TestData.chat;
import static com.example.backend.support.TestData.message;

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
        // ARRANGE: the fake service throws "not found", like the real one does for a missing chat
        when(messageService.getAllMessages(CHAT_ID))
            .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        // ACT + ASSERT: GET /api/chats/1/messages should come back as 404
        mockMvc.perform(get("/api/chats/{chatId}/messages", CHAT_ID))
            .andExpect(status().isNotFound());
    }

}