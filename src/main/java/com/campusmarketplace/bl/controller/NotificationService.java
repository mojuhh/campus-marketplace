package com.campusmarketplace.bl.controller;

import com.campusmarketplace.bl.model.Notification;
import com.campusmarketplace.bl.model.User;
import com.campusmarketplace.bl.observer.NotificationObserver;
import com.campusmarketplace.bl.repository.NotificationRepository;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates notification persistence and GoF Observer dispatch.
 */
public class NotificationService {
    private final NotificationRepository repo;
    private final List<NotificationObserver> observers = new ArrayList<>();

    public NotificationService(NotificationRepository repo) {
        this.repo = repo;
    }

    public void addObserver(NotificationObserver observer) {
        if (observer != null) observers.add(observer);
    }

    public void removeObserver(NotificationObserver observer) {
        observers.remove(observer);
    }

    public Notification notifyUser(User user, String message) {
        if (user == null) return null;
        Notification saved = repo.save(user.createNotification(message));
        for (NotificationObserver o : observers) {
            o.onNotificationCreated(saved);
        }
        return saved;
    }

    public List<Notification> getNotificationsFor(User user) {
        if (user == null) return List.of();
        return repo.findByUserId(user.getUserId());
    }
}
