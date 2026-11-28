package com.campusmarketplace.ui.views.auth;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.VerificationToken;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import com.campusmarketplace.ui.navigation.SceneNavigator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** UC1 – Registration + email verification (JavaFX). */
public class RegisterVerifyView extends VBox {
    public RegisterVerifyView(SceneNavigator nav) {
        setAlignment(Pos.CENTER);
        setSpacing(16);
        setPadding(new Insets(40));
        setStyle("-fx-background-color: #f4f6fb;");

        Label title = new Label("Create Account");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #2a5caa;");

        // --- Registration tab ---
        TextField nameF  = new TextField(); nameF.setPromptText("Full name");
        TextField emailF = new TextField(); emailF.setPromptText("University email");
        PasswordField pwF = new PasswordField(); pwF.setPromptText("At least 8 characters");
        Button regBtn = FxForm.primaryBtn("Register");

        VBox regPane = new VBox(10, new Label("Full name:"), nameF,
                new Label("University email:"), emailF,
                new Label("Password (min 8):"), pwF, regBtn);
        regPane.setPadding(new Insets(10));

        // --- Verify tab ---
        TextField tokenF = new TextField(); tokenF.setPromptText("6-digit token");
        Button verifyBtn = FxForm.primaryBtn("Verify email");

        VBox verPane = new VBox(10, new Label("Verification token:"), tokenF, verifyBtn);
        verPane.setPadding(new Insets(10));

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        Tab t1 = new Tab("1. Register", regPane);
        Tab t2 = new Tab("2. Verify email", verPane);
        tabs.getTabs().addAll(t1, t2);

        Button backBtn = new Button("Back to login");

        VBox card = new VBox(14, tabs, backBtn);
        card.setPadding(new Insets(24));
        card.setMaxWidth(380);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, #ccc, 10, 0, 0, 2);");

        getChildren().addAll(title, card);

        regBtn.setOnAction(e -> {
            try {
                VerificationToken tok = MarketplaceContext.getInstance().auth()
                        .register(nameF.getText(), emailF.getText(), pwF.getText());
                AlertHelper.info("Registered! Verify your email.\nToken: " + tok.getToken());
                tabs.getSelectionModel().select(t2);
            } catch (RuntimeException ex) {
                AlertHelper.error(ex.getMessage());
            }
        });

        verifyBtn.setOnAction(e -> {
            try {
                MarketplaceContext.getInstance().auth().verifyEmail(tokenF.getText());
                AlertHelper.info("Email verified. You can now log in.");
                nav.showLogin();
            } catch (RuntimeException ex) {
                AlertHelper.error(ex.getMessage());
            }
        });

        backBtn.setOnAction(e -> nav.showLogin());
    }
}
