package com.example.orchestrator.repository;

import com.example.orchestrator.model.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {

  List<Message> findByChatIdOrderByCreatedAtAsc(Long chatId);

  void deleteByChatId(Long chatId);
}
