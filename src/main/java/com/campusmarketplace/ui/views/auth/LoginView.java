package com.campusmarketplace.ui.views.auth;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.Session;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import com.campusmarketplace.ui.navigation.SceneNavigator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** UC2 – Login screen (JavaFX). */
public class LoginView extends VBox {
    public LoginView(SceneNavigator nav) {
        setAlignment(Pos.CENTER);
        setSpacing(16);
        setPadding(new Insets(40));
        setStyle("-fx-background-color: #f4f6fb;");

        Label title = new Label("Campus Marketplace");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #2a5caa;");

        TextField emailField = new TextField();
        emailField.setPromptText("University email");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        Label hint = new Label();
        hint.setStyle("-fx-text-fill: red;");

        Button loginBtn = FxForm.primaryBtn("Log in");
        loginBtn.setPrefWidth(260);
        Button registerBtn = new Button("Create account / Verify email");
        registerBtn.setPrefWidth(260);

        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(30));
        card.setMaxWidth(340);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, #ccc, 10, 0, 0, 2);");
        card.getChildren().addAll(
                new Label("University email:"), emailField,
                new Label("Password:"), passField,
                hint, loginBtn, registerBtn
        );

        getChildren().addAll(title, card);

        Runnable doLogin = () -> {
            try {
                Session session = MarketplaceContext.getInstance().auth()
                        .login(emailField.getText(), passField.getText());
                hint.setText("");
                nav.onLoginSuccess(session.getUser().getRole(), session.getUser().getName());
            } catch (RuntimeException ex) {
                passField.clear();
                hint.setText(ex.getMessage());
                if (ex.getMessage() != null && ex.getMessage().contains("locked")) {
                    loginBtn.setDisable(true);
                }
            }
        };
        loginBtn.setOnAction(e -> doLogin.run());
        passField.setOnAction(e -> doLogin.run());
        registerBtn.setOnAction(e -> nav.showRegister());
    }
}
