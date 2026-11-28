package com.campusmarketplace.ui.views.admin;

import com.campusmarketplace.ui.navigation.SceneNavigator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AdminShellView extends BorderPane {
    public AdminShellView(String name, SceneNavigator nav) {
        setStyle("-fx-background-color: #f4f6fb;");

        // ── Top bar ───────────────────────────────────────────────
        Label hi = new Label("Admin console – " + name);
        hi.setFont(Font.font("System", FontWeight.BOLD, 15));
        hi.setStyle("-fx-text-fill: #2a5caa;");
        Button logout = new Button("Log out");
        logout.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white;");
        logout.setOnAction(e -> nav.logout());

        HBox topBar = new HBox(hi, new Region(), logout);
        HBox.setHgrow(topBar.getChildren().get(1), Priority.ALWAYS);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 16, 10, 16));
        topBar.setStyle("-fx-background-color: white; -fx-effect: dropshadow(gaussian,#ccc,6,0,0,2);");
        setTop(topBar);

        // ── Tabs ──────────────────────────────────────────────────
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: #f4f6fb;");

        Tab reportsTab = new Tab("Reports",       new ReportsDashboardView());
        Tab usersTab   = new Tab("Manage users",  new ManageUsersView());
        tabs.getTabs().addAll(reportsTab, usersTab);

        setCenter(tabs);
    }
}
