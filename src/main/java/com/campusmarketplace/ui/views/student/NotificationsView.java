package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.Notification;
import com.campusmarketplace.bl.observer.NotificationObserver;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

/** Notifications view with GoF Observer (JavaFX). */
public class NotificationsView extends BorderPane implements StudentShellView.Refreshable, NotificationObserver {
    private final ListView<String> list = new ListView<>();

    public NotificationsView() {
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #f4f6fb;");
        Label heading = new Label("Notifications");
        heading.setStyle("-fx-font-size:16; -fx-font-weight:bold; -fx-text-fill:#2a5caa;");
        setTop(new VBox(4, heading));
        setCenter(list);
        MarketplaceContext.getInstance().notifications().addObserver(this);
        refresh();
    }

    @Override public void onNotificationCreated(Notification n) {
        Platform.runLater(this::refresh);
    }

    @Override public void refresh() {
        MarketplaceContext ctx = MarketplaceContext.getInstance();
        List<Notification> notifs = ctx.notifications().getNotificationsFor(ctx.auth().getCurrentUser());
        list.getItems().clear();
        for (int i = notifs.size() - 1; i >= 0; i--) list.getItems().add(notifs.get(i).getMessage());
    }
}
