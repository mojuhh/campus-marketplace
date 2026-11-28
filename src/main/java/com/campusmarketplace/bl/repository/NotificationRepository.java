package com.campusmarketplace.bl.repository;

import com.campusmarketplace.bl.model.Notification;
import java.util.List;

public interface NotificationRepository {
    Notification save(Notification notification);
    List<Notification> findByUserId(int userId);
}
