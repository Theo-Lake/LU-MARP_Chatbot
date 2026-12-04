package com.example.backend.service;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.backend.client.LLmProxyClient;
import com.example.backend.client.RetrievalClient;
import com.example.backend.model.Chat;
import com.example.backend.model.Message;
import com.example.backend.repository.ChatRepository;
import com.example.backend.repository.MessageRepository;
import static com.example.backend.support.TestData.chat;

@ExtendWith(MockitoExtension.class)
public class MessageServiceTest {
    
    private static final long CHAT_ID = 1;

    // Since messageService uses each one of these, @mock, creates a "fake" test double of these to test the service
    @Mock private MessageRepository messageRepository;
    @Mock private ChatRepository chatRepository;
    @Mock private LLmProxyClient lLmProxyClient;
    @Mock private RetrievalClient retrievalClient;

    // Injecting the mocks into the REAL service.
    @InjectMocks private MessageService messageService;
    // Message Service 
    private Chat stubExistingChat(){
        Chat testChat = chat(); //Creates a test chat
        when(chatRepository.findById(CHAT_ID)).thenReturn(Optional.of(testChat));
        // When REAL service asks for chat 1 the FAKE chat repository returns this chat.
        when(messageRepository.save(any(Message.class))).thenAnswer(inv -> inv.getArgument(0));
        // This is so that when the service calls save on the FAKE repository, it just returns the message it was given, instead of actually saving.
        return testChat;
    }

    // naming convention = method_situation_expectedResult

    @Test 
    void getAllmessages_chatDoesntExist_404(){

    }

    @Test 
     void createMessage_withChunks_sendsToLlm(){

     }

     @Test 
     void createMessage_zeroChunks_returnsNoSourceFound(){

     }

}
