package com.campusmarketplace.ui.components;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public final class AlertHelper {
    private AlertHelper() { }

    public static void error(String message) {
        Alert a = new Alert(AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }

    public static void info(String message) {
        Alert a = new Alert(AlertType.INFORMATION);
        a.setTitle("Campus Marketplace");
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}
