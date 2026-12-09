package com.example.backend.unit.service;

import com.example.backend.service.ChatService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.backend.dto.chat.CreateChatRequest;
import com.example.backend.model.Chat;
import com.example.backend.repository.ChatRepository;

@ExtendWith(MockitoExtension.class)
public class ChatServiceTest {

    private static final long CHAT_ID = 1;

    @Mock private ChatRepository chatRepository;

    @InjectMocks private ChatService chatService;


    @Test 
    void saveChat_withTitle_savesChatWithThatTitle(){
        CreateChatRequest request = new CreateChatRequest();
        request.setTitle("LateSubmissions");

        chatService.saveChat(request);

        ArgumentCaptor<Chat> captor = ArgumentCaptor.forClass(Chat.class);
        verify(chatRepository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("LateSubmissions");
    }

    @Test 
    void deleteChatById_chatExists_deletesChat(){
        // create fake chat to be deleted
        Chat testChat = new Chat();
        testChat.setTitle("LateSubmissions");
        when(chatRepository.findById(CHAT_ID)).thenReturn(Optional.of(testChat));
        // When REAL service asks for chat 1 the FAKE chat repository returns this chat.

        chatService.deleteChatById(CHAT_ID);

        //This is not testing the DB, this is testing what the service told the repositories to do.
        verify(chatRepository).deleteById(CHAT_ID);

    }
}