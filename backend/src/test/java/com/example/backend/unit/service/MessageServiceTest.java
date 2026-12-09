package com.example.backend.unit.service;

import com.example.backend.service.MessageService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.client.LLmProxyClient;
import com.example.backend.client.RetrievalClient;
import com.example.backend.dto.LLMproxy.CreateLLMproxyRequest;
import com.example.backend.dto.message.MessageResponse;
import com.example.backend.model.Chat;
import com.example.backend.model.Message;
import com.example.backend.model.MessageRole;
import com.example.backend.model.ProxyMessage;
import com.example.backend.repository.ChatRepository;
import com.example.backend.repository.MessageRepository;
import static com.example.backend.unit.support.TestData.chat;
import static com.example.backend.unit.support.TestData.llmResponse;
import static com.example.backend.unit.support.TestData.message;
import static com.example.backend.unit.support.TestData.messageRequest;
import static com.example.backend.unit.support.TestData.searchResponse;
import static com.example.backend.unit.support.TestData.searchResult;

@ExtendWith(MockitoExtension.class)
public class MessageServiceTest {
    
    private static final long CHAT_ID = 1;

    // Since messageService uses each one of these, @mock, creates a "fake" test double of these to test the service
    @Mock private MessageRepository messageRepository;
    @Mock private ChatRepository chatRepository;
    @Mock private LLmProxyClient llmProxyClient;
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
        //Creates mock situation where fake repository return that chat1 doesnt exist.
        when(chatRepository.findById(CHAT_ID)).thenReturn(Optional.empty());

        assertThatExceptionOfType(ResponseStatusException.class)
        .isThrownBy(() -> messageService.getAllMessages(CHAT_ID))
        .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        // verifies that no real method was called on fake message repository
        verifyNoInteractions(messageRepository);
    }

    @Test 
     void createMessage_withChunks_sendsToLlm(){
        Chat testChat = stubExistingChat(); //creating fake chat

        // Setting up the chat history with an earlier message
        when(messageRepository.findByChatIdOrderByCreatedAtAsc(CHAT_ID))
            .thenReturn(List.of(message("Earlier question", testChat, MessageRole.user)));

        // Fake retrieval client response
        when(retrievalClient.search(any())).thenReturn(searchResponse(
            searchResult("Handbook", 3, "https://marp/handbook", "Late work loses 10%")
        ));

        // Fake LLM answers
        when(llmProxyClient.generate(any())).thenReturn(llmResponse("You lose 10% of your grade.", "TestModel"));

        List<MessageResponse> result = messageService.createMessage(CHAT_ID, messageRequest("How much of my grade do i lose if i am very late?", "TestModel"));

        // Asserting that the result of creating a message has the user's question AND llms answer.
        assertThat(result).hasSize(2);

        // creates empty net to capture a createLLmproxyRequest, which is the object the service sends to llm (for context)
        ArgumentCaptor<CreateLLMproxyRequest> captor = ArgumentCaptor.forClass(CreateLLMproxyRequest.class);
     
        //Catching citations that live in the PROMPT not in the result or llm, and verifies that generate was called.
        verify(llmProxyClient).generate(captor.capture());

        //getting the value
        ProxyMessage systemMessage = captor.getValue().getMessages().get(0);

        // checking if the system message is not the user message.
        assertThat(systemMessage.getRole()).isEqualTo(MessageRole.system);

        // asserting that the fake retrieval returned the correct fake passage.
        assertThat(systemMessage.getContent()).contains("[Handbook, p.3, https://marp/handbook]");
    
    }


}
