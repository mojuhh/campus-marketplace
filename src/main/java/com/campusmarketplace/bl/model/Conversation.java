package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Conversation thread about a listing.
 * GRASP Creator for Message.
 */
public class Conversation implements Serializable {
    private static final long serialVersionUID = 1L;

    private int conversationId;
    private final Listing listing;
    private final Student buyer;
    private final LocalDateTime createdAt;
    private final List<Message> messages = new ArrayList<>();

    public Conversation(int conversationId, Listing listing, Student buyer) {
        this.conversationId = conversationId;
        this.listing = listing;
        this.buyer = buyer;
        this.createdAt = LocalDateTime.now();
    }

    public Message addMessage(Student sender, String text) {
        if (sender == null || text == null || text.isBlank()) {
            throw new IllegalArgumentException("Sender and message text are required.");
        }
        Message m = new Message(messages.size() + 1, sender, text.trim());
        messages.add(m);
        return m;
    }

    public List<Message> getHistory() { return Collections.unmodifiableList(messages); }
    public int getConversationId() { return conversationId; }
    public void setConversationId(int conversationId) { this.conversationId = conversationId; }
    public Listing getListing() { return listing; }
    public Student getBuyer() { return buyer; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
