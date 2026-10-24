package com.example.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity 
@Table(name = "messages")
public class Message {

    public Message () {}
    public Message (
        String content, 
        Chat chat,
        MessageRole role
    ) {
        this.content = content;
        this.chat = chat;
        this.role = role;
    }
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    private MessageRole role;

    private LocalDateTime createdAt;

    public Long getId () {return id;}

    public String getContent () {return content;}
    public void setContent (String content) {this.content = content;}

    public MessageRole getRole() {return role;}
    public void setRole(MessageRole role) {this.role = role;}

    public LocalDateTime getCreatedAt () {return createdAt;}
    @PrePersist 
    protected void setCreationTime () {createdAt = LocalDateTime.now();}


    @ManyToOne
    @JoinColumn(name = "chat_id", nullable = false)
    private Chat chat;
    
    public Chat getChat () {return chat;}
    public void setChat (Chat chat) {this.chat = chat;}

}
