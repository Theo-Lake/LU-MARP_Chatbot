package com.example.orchestrator.dto.message;

import com.example.orchestrator.model.Message;
import com.example.orchestrator.model.MessageRole;
import java.time.LocalDateTime;

public class MessageResponse {
  public MessageResponse(Message message) {
    this.id = message.getId();
    this.content = message.getContent();
    this.role = message.getRole();
    this.model = message.getModel();
    this.createdAt = message.getCreatedAt();
    this.judgesChoice = message.getJudgesChoice();
  }

  private Long id;
  private String content;
  private MessageRole role;
  private String model;
  private LocalDateTime createdAt;
  private Boolean judgesChoice;

  public Long getId() {
    return id;
  }

  public String getContent() {
    return content;
  }

  public MessageRole getRole() {
    return role;
  }

  public String getModel() {
    return model;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public Boolean getJudgesChoice() {
    return judgesChoice;
  }
}
