package com.campusmarketplace;

import com.campusmarketplace.ui.navigation.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        new SceneNavigator(primaryStage).start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
