package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;

    private int notificationId;
    private int userId;
    private String message;
    private Channel channel;
    private boolean isRead;
    private LocalDateTime createdAt;

    public Notification(int notificationId, int userId, String message, Channel channel) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.message = message;
        this.channel = channel;
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
    }

    public void markRead() { this.isRead = true; }
    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }
    public int getUserId() { return userId; }
    public String getMessage() { return message; }
    public Channel getChannel() { return channel; }
    public boolean isRead() { return isRead; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
