package com.example.ecganomalies.model;

// ChatMessage.java


import java.util.Date;
import java.util.UUID;

public class ChatMessage {

    private String messageId;
    private String content;
    private String sender; // "user" or "bot"
    private Date timestamp;
    private boolean isTyping;

    // Constructors
    public ChatMessage() {
        this.messageId = UUID.randomUUID().toString();
        this.timestamp = new Date();
    }

    public ChatMessage(String content, String sender) {
        this();
        this.content = content;
        this.sender = sender;
    }

    // Getters and Setters
    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public boolean isTyping() { return isTyping; }
    public void setTyping(boolean typing) { isTyping = typing; }

    public boolean isUser() {
        return "user".equals(sender);
    }

    public boolean isBot() {
        return "bot".equals(sender);
    }
}
