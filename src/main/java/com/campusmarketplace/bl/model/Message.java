package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int messageId;
    private final Student sender;
    private final String text;
    private final LocalDateTime sentAt;
    private boolean isRead;

    public Message(int messageId, Student sender, String text) {
        this.messageId = messageId;
        this.sender = sender;
        this.text = text;
        this.sentAt = LocalDateTime.now();
        this.isRead = false;
    }

    public void markRead() { this.isRead = true; }
    public int getMessageId() { return messageId; }
    public Student getSender() { return sender; }
    public String getText() { return text; }
    public LocalDateTime getSentAt() { return sentAt; }
    public boolean isRead() { return isRead; }
}
