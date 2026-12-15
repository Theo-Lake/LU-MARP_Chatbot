package com.example.orchestrator.unit.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.orchestrator.model.Chat;
import com.example.orchestrator.model.Message;
import com.example.orchestrator.model.MessageRole;
import com.example.orchestrator.repository.ChatRepository;
import com.example.orchestrator.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
public class ChatRepositoryTest {
  @Autowired private ChatRepository chatRepository;
  @Autowired private TestEntityManager entityManager;
  @Autowired private MessageRepository messageRepository;

  @Test
  void deleteChat_chatWithMessages_deleteChatAndMessages() {

    Chat chat = chatRepository.save(new Chat("Late submissions"));
    messageRepository.save(new Message("Can I submit late?", chat, MessageRole.user, null));
    messageRepository.save(
        new Message("Yes, with a penalty.", chat, MessageRole.assistant, "test-model"));
    Long chatId = chat.getId();

    entityManager.flush();
    entityManager.clear();
    chatRepository.deleteById(chatId);
    chatRepository.flush();

    assertThat(chatRepository.findById(chatId)).isEmpty();
    assertThat(messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)).isEmpty();
  }
}
