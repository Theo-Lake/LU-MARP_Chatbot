package com.example.backend.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.backend.repository.ChatRepository;
import com.example.backend.repository.MessageRepository;

@ExtendWith(MockitoExtension.class)
public class ChatServiceTest {

    @Mock private final ChatRepository chatRepository;
    @Mock private final MessageRepository messageRepository;

    @InjectMocks private ChatService chatService;
}