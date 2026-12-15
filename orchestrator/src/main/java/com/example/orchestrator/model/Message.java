package com.example.orchestrator.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
public class Message {

  public Message() {}

  public Message(String content, Chat chat, MessageRole role, String model) {
    this.content = content;
    this.chat = chat;
    this.role = role;
    this.model = model;
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "TEXT")
  private String content;

  private String model;

  @Enumerated(EnumType.STRING)
  private MessageRole role;

  private LocalDateTime createdAt;

  private Boolean judgesChoice; // council: true = picked, false = other, null = not council

  public Long getId() {
    return id;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public MessageRole getRole() {
    return role;
  }

  public void setRole(MessageRole role) {
    this.role = role;
  }

  public String getModel() {
    return model;
  }

  public void setModel(String model) {
    this.model = model;
  }

  public Boolean getJudgesChoice() {
    return judgesChoice;
  }

  public void setJudgesChoice(Boolean judgesChoice) {
    this.judgesChoice = judgesChoice;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  @PrePersist
  protected void setCreationTime() {
    createdAt = LocalDateTime.now();
  }

  @ManyToOne
  @JoinColumn(name = "chat_id", nullable = false)
  private Chat chat;

  public Chat getChat() {
    return chat;
  }

  public void setChat(Chat chat) {
    this.chat = chat;
  }
}
