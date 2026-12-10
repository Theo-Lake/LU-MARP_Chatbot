package com.example.backend.dto.LLMproxy;

import com.example.backend.model.ProxyMessage;
import java.util.List;

public class CreateCouncilRequest {
  private List<ProxyMessage> messages;
  private List<String> models;

  public List<String> getModels() {
    return models;
  }

  public void setModels(List<String> models) {
    this.models = models;
  }

  public List<ProxyMessage> getMessages() {
    return messages;
  }

  public void setMessages(List<ProxyMessage> messages) {
    this.messages = messages;
  }
}
