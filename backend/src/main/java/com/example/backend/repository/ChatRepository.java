package com.example.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.model.Chat;

public interface ChatRepository extends JpaRepository <Chat, Long> {
    
}
