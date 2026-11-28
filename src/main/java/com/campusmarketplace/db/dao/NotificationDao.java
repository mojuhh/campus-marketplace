package com.campusmarketplace.db.dao;

import com.campusmarketplace.bl.model.Notification;
import com.campusmarketplace.bl.repository.NotificationRepository;
import com.campusmarketplace.db.DataAccessException;
import com.campusmarketplace.db.DatabaseManager;
import java.util.List;

public class NotificationDao implements NotificationRepository {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override
    public synchronized Notification save(Notification notification) {
        if (notification == null) throw new DataAccessException("Cannot save null notification.");
        if (notification.getNotificationId() <= 0) {
            notification.setNotificationId(db.nextId());
        }
        db.getState().notifications.add(notification);
        db.commit();
        return notification;
    }

    @Override
    public synchronized List<Notification> findByUserId(int userId) {
        return db.getState().notifications.stream()
                .filter(n -> n.getUserId() == userId)
                .toList();
    }
}
