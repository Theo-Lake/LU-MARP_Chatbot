package com.example.orchestrator.unit.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.orchestrator.model.Chat;
import com.example.orchestrator.model.Message;
import com.example.orchestrator.model.MessageRole;
import com.example.orchestrator.repository.ChatRepository;
import com.example.orchestrator.repository.MessageRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
public class MessageRepositoryTest {
  @Autowired private MessageRepository messageRepository;
  @Autowired private ChatRepository chatRepository;

  @Test
  void findByChatIdOrderByCreatedAtAsc_twoChats_returnsOnlyThatChatsMessagesInOrder() {
    Chat chatA = chatRepository.save(new Chat("Chat A"));
    Chat chatB = chatRepository.save(new Chat("Chat B"));

    Long idA = chatA.getId();

    messageRepository.save(new Message("Goopy", chatB, MessageRole.user, null));
    messageRepository.save(new Message("Goopert", chatB, MessageRole.assistant, "test-model"));

    messageRepository.save(new Message("Hi", chatA, MessageRole.user, null));
    messageRepository.save(new Message("Hello", chatA, MessageRole.assistant, "test-model"));

    List<Message> result = messageRepository.findByChatIdOrderByCreatedAtAsc(idA);

    assertThat(result).extracting(Message::getContent).containsExactly("Hi", "Hello");
  }
}
