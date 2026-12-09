package com.example.backend.repository;

import com.example.backend.model.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {

  List<Message> findByChatIdOrderByCreatedAtAsc(Long chatId);

  void deleteByChatId(Long chatId);
}
