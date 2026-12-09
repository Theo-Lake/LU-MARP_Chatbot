package com.example.backend.unit.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.backend.controller.ChatController;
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
    void getAllChats_chatsExist_returnsListOfChats() throws Exception{
        when(chatService.getAllChats())
        .thenReturn(List.of(
            new ChatResponse(new Chat("Submission Deadlines")),
            new ChatResponse(new Chat("Exam Resits"))));

        mockMvc.perform(get("/api/chats"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].title").value("Submission Deadlines"));
    }
    
     @Test
    void getChatById_validId_returnsChat() throws Exception{
        when(chatService.getChatById(CHAT_ID))
        .thenReturn(new ChatResponse(new Chat("Exam Resits")));

        mockMvc.perform(get("/api/chats/{id}", CHAT_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Exam Resits"));
    }
    
    @Test
    void deleteChatById_validId_returns204() throws Exception{
        mockMvc.perform(delete("/api/chats/{id}", CHAT_ID))
        .andExpect(status().isNoContent());

        verify(chatService).deleteChatById(CHAT_ID);
    }

    @Test 
    void updateChatById_validId_updatesTitle() throws Exception{

        //fake service returns updated chat
        when(chatService.updateChatById(eq(CHAT_ID), any(CreateChatRequest.class)))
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
