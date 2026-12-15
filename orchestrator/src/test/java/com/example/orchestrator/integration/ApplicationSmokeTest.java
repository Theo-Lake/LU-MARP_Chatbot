package com.example.orchestrator.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.orchestrator.controller.ChatController;
import com.example.orchestrator.controller.MessageController;
import com.example.orchestrator.repository.ChatRepository;
import com.example.orchestrator.repository.MessageRepository;
import com.example.orchestrator.service.ChatService;
import com.example.orchestrator.service.MessageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc // needed for MockMvc to work
@AutoConfigureTestDatabase
class ApplicationSmokeTest {

  // Autowired puts the matching instance of the class into the test class which allows to test the
  // actual implementations of the controllers and services.
  @Autowired private ChatController chatController;

  @Autowired private MessageController messageController;

  @Autowired private MessageService messageService;

  @Autowired private ChatService chatService;

  @Autowired private ChatRepository chatRepository;

  @Autowired private MessageRepository messageRepository;

  // MockMvc is used to simulate HTTP requests and test the web layer without starting a full HTTP
  // server.
  @Autowired private MockMvc mockMvc;

  @Test
  void dataBaseConnectionTest() {
    // This test checks if the application context loads successfully and the database connection is
    // established.
    assertThatCode(() -> chatRepository.count()).doesNotThrowAnyException();

    assertThatCode(() -> messageRepository.count()).doesNotThrowAnyException();
    // Not checking if tables are empty, checking if database answers at all.
  }

  @Test // Tests a single endpoint to see if Request --> ... --> response works.
  void testSingleEndpoint() throws Exception {
    mockMvc.perform(get("/api/chats")).andExpect(status().isOk());
  }

  @Test
  // Tests if the orchestrator starts at all.
  void contextLoads() {
    assertThat(chatController).isNotNull();
    assertThat(messageController).isNotNull();
    assertThat(messageService).isNotNull();
    assertThat(chatService).isNotNull();
  }
}
