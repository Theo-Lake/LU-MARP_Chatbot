package com.example.orchestrator.dto.LLMproxy;

import com.example.orchestrator.model.ProxyMessage;
import java.util.List;

public class CreateLLMproxyRequest {

  private List<ProxyMessage> messages;
  private String model;

  public String getModel() {
    return model;
  }

  public void setModel(String model) {
    this.model = model;
  }

  public List<ProxyMessage> getMessages() {
    return messages;
  }

  public void setMessages(List<ProxyMessage> messages) {
    this.messages = messages;
  }
}
