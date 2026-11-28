package com.campusmarketplace.bl.observer;

import com.campusmarketplace.bl.model.Notification;

/**
 * GoF Observer interface for real-time notification updates.
 */
public interface NotificationObserver {
    void onNotificationCreated(Notification notification);
}
