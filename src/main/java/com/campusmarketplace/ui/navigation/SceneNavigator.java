package com.campusmarketplace.ui.navigation;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.ui.views.admin.AdminShellView;
import com.campusmarketplace.ui.views.auth.LoginView;
import com.campusmarketplace.ui.views.auth.RegisterVerifyView;
import com.campusmarketplace.ui.views.student.StudentShellView;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Switches JavaFX scenes. Routes to the Student or Admin shell by role. */
public class SceneNavigator {
    private final Stage stage;

    public SceneNavigator(Stage stage) {
        this.stage = stage;
        this.stage.setTitle("Campus Marketplace");
        this.stage.setMinWidth(1000);
        this.stage.setMinHeight(650);
    }

    public void start() {
        showLogin();
        stage.show();
    }

    public void showLogin()    { setRoot(new LoginView(this)); }
    public void showRegister() { setRoot(new RegisterVerifyView(this)); }

    public void onLoginSuccess(String role, String displayName) {
        if ("ADMIN".equals(role)) setRoot(new AdminShellView(displayName, this));
        else setRoot(new StudentShellView(displayName, this));
    }

    public void logout() {
        MarketplaceContext.getInstance().auth().logout();
        showLogin();
    }

    public Stage getStage() { return stage; }

    private void setRoot(Parent root) {
        if (stage.getScene() == null) {
            stage.setScene(new Scene(root, 1000, 650));
        } else {
            stage.getScene().setRoot(root);
        }
    }
}
