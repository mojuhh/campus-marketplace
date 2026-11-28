package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Session implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String sessionId;
    private final User user;
    private final LocalDateTime createdAt;
    private LocalDateTime lastActivityAt;

    public Session(String sessionId, User user) {
        this.sessionId = sessionId;
        this.user = user;
        this.createdAt = LocalDateTime.now();
        this.lastActivityAt = this.createdAt;
    }

    public void touch() { this.lastActivityAt = LocalDateTime.now(); }
    public String getSessionId() { return sessionId; }
    public User getUser() { return user; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastActivityAt() { return lastActivityAt; }
}
