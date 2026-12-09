package com.example.backend.integration;

import static com.example.backend.unit.support.TestData.llmResponse;
import static com.example.backend.unit.support.TestData.searchResponse;
import static com.example.backend.unit.support.TestData.searchResult;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.backend.client.LLmProxyClient;
import com.example.backend.client.RetrievalClient;
import com.example.backend.model.Chat;
import com.example.backend.repository.ChatRepository;

import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
@Transactional // undoes everything done to db afer its finished
public class MessageIntegrationTest {
    @Autowired private MockMvc mockMvc; // real
    @Autowired ChatRepository chatRepository; // real
    @MockitoBean LLmProxyClient lLmProxyClient; // fake
    @MockitoBean RetrievalClient retrievalClient; // fake

    @Test
    void createMessage_realDatabase_savesQuestionAndAnswer() throws Exception{
        Long chatId = chatRepository.save(new Chat("Test chat")).getId();

        when(retrievalClient.search(any()))
            .thenReturn(searchResponse(searchResult("MARP", 12, "http://marp.pdf", "Late work loses marks")));
        when(lLmProxyClient.generate(any()))
            .thenReturn(llmResponse("Up to 5 days.", "test-model"));

        mockMvc.perform(post("/api/chats/{chatId}/messages", chatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\": \"How late can I submit?\", \"model\": \"test-model\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/chats/{chatId}/messages", chatId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].role").value("user"))
            .andExpect(jsonPath("$[0].content").value("How late can I submit?"))
            .andExpect(jsonPath("$[1].role").value("assistant"))
            .andExpect(jsonPath("$[1].content").value("Up to 5 days."));
    }
    
}
