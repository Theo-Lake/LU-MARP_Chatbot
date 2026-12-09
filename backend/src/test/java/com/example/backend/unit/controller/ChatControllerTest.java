package com.example.backend.unit.controller;

import com.example.backend.controller.ChatController;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.backend.dto.chat.ChatResponse;
import com.example.backend.dto.chat.CreateChatRequest;
import com.example.backend.model.Chat;
import com.example.backend.service.ChatService;

@WebMvcTest(ChatController.class)
public class ChatControllerTest {
    
    private static final long CHAT_ID = 1;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ChatService chatService;
    // fake service

    @Test 
    void updateChatById_validId_updatesTitle() throws Exception{

        //fake service returns updated chat
        when(chatService.updateChatById(CHAT_ID, any(CreateChatRequest.class)))
        .thenReturn(new ChatResponse(new Chat("New title")));

        mockMvc.perform(put("/api/chats/{id}", CHAT_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\": \"New title\"}"))
        .andExpect(status().isOk())                   
        .andExpect(jsonPath("$.title").value("New title")); 
    }

    @Test 
    void createChat_validTitle_returns201AndTitle() throws Exception{

        when(chatService.saveChat(any(CreateChatRequest.class)))
        .thenReturn(new Chat("New Chat"));

        mockMvc.perform(post("/api/chats")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\": \"New Chat\"}"))
        .andExpect(status().isCreated())                   
        .andExpect(jsonPath("$.title").value("New Chat")); 

    }

}
