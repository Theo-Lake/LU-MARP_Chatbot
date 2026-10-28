package com.example.backend.dto.LLMproxy;
import com.example.backend.model.MessageRole;

public class CreateLLMproxyRequest {
    private MessageRole role;
    private String content;

    public MessageRole GetMessageRole(){return role;}
    public void SetMessageRole(MessageRole role){this.role = role;}

    public String GetContent(){return content;}
    public void SetContent(String content){this.content = content;}
}
}
