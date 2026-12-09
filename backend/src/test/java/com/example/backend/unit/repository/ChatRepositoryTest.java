package com.example.backend.unit.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.example.backend.model.Chat;
import com.example.backend.model.Message;
import com.example.backend.model.MessageRole;
import com.example.backend.repository.ChatRepository;
import com.example.backend.repository.MessageRepository;

@DataJpaTest
public class ChatRepositoryTest {
    @Autowired private ChatRepository chatRepository;
    @Autowired private TestEntityManager entityManager;
    @Autowired private MessageRepository messageRepository;
    
    @Test
    public void deleteChat_chatWithMessages_deleteChatAndMessages() {
        
        Chat chat = chatRepository.save(new Chat("Late submissions"));
        messageRepository.save(new Message("Can I submit late?", chat, MessageRole.user, null));
        messageRepository.save(new Message("Yes, with a penalty.", chat, MessageRole.assistant, "test-model"));
        Long chatId = chat.getId();

        entityManager.flush();
        entityManager.clear();
        chatRepository.deleteById(chatId);
        chatRepository.flush();

        assertThat(chatRepository.findById(chatId)).isEmpty();
        assertThat(messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)).isEmpty();
    }

}
