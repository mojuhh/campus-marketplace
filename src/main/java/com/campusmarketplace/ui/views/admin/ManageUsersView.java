package com.campusmarketplace.ui.views.admin;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.*;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

/** UC12 – User management: search, suspend, reactivate, delete (JavaFX). */
public class ManageUsersView extends BorderPane {
    private final TableView<User> table = new TableView<>();
    private final TextField searchF = new TextField();

    public ManageUsersView() {
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #f4f6fb;");

        TableColumn<User, String> nameCol  = col("Name",   User::getName);
        TableColumn<User, String> emailCol = col("Email",  User::getUniversityEmail);
        TableColumn<User, String> stCol    = col("Status", u ->
                u.getStatus().name() + (u.getSuspensionType() != SuspensionType.NONE
                        ? " (" + u.getSuspensionType() + ")" : ""));
        table.getColumns().addAll(nameCol, emailCol, stCol);
        FxForm.readOnlyTable(table);

        searchF.setPromptText("Search by name or email...");
        Button goBtn = new Button("Search");
        goBtn.setOnAction(e -> refresh());
        searchF.setOnAction(e -> refresh());
        searchF.textProperty().addListener((obs, oldVal, newVal) -> refresh());

        HBox topBar = new HBox(8, searchF, goBtn);
        topBar.setPadding(new Insets(0, 0, 8, 0));
        HBox.setHgrow(searchF, Priority.ALWAYS);

        ComboBox<SuspensionType> durBox = new ComboBox<>();
        durBox.getItems().addAll(SuspensionType.DAYS_7, SuspensionType.DAYS_30, SuspensionType.PERMANENT);
        durBox.getSelectionModel().selectFirst();

        Button suspendBtn    = FxForm.dangerBtn("Suspend");
        Button reactivateBtn = new Button("Reactivate");
        reactivateBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill:white;");
        Button deleteBtn = FxForm.dangerBtn("Delete");

        suspendBtn.setOnAction(e -> {
            User u = table.getSelectionModel().getSelectedItem();
            if (u == null) { AlertHelper.error("Select a user first."); return; }
            try {
                MarketplaceContext ctx = MarketplaceContext.getInstance();
                ctx.admin().suspendUser((Admin) ctx.auth().getCurrentUser(), u, durBox.getValue(), "Admin suspension");
                refresh();
            } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        });

        reactivateBtn.setOnAction(e -> {
            User u = table.getSelectionModel().getSelectedItem();
            if (u == null) { AlertHelper.error("Select a user first."); return; }
            try {
                MarketplaceContext ctx = MarketplaceContext.getInstance();
                ctx.admin().reactivateUser((Admin) ctx.auth().getCurrentUser(), u);
                refresh();
            } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        });

        deleteBtn.setOnAction(e -> {
            User u = table.getSelectionModel().getSelectedItem();
            if (u == null) { AlertHelper.error("Select a user first."); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm");
            confirm.setContentText("Delete " + u.getName() + "? This cannot be undone.");
            confirm.showAndWait().ifPresent(r -> {
                if (r == ButtonType.OK) {
                    MarketplaceContext ctx = MarketplaceContext.getInstance();
                    ctx.admin().deleteUser((Admin) ctx.auth().getCurrentUser(), u);
                    refresh();
                }
            });
        });

        HBox toolbar = new HBox(8, durBox, suspendBtn, reactivateBtn, deleteBtn);
        toolbar.setPadding(new Insets(8, 0, 0, 0));

        VBox top = new VBox(topBar);
        setTop(top);
        setCenter(table);
        setBottom(toolbar);
        refresh();
    }

    private void refresh() {
        List<User> users = MarketplaceContext.getInstance().admin().searchUsers(searchF.getText());
        table.getItems().setAll(users);
    }

    private <T> TableColumn<User, T> col(String name, java.util.function.Function<User, T> fn) {
        TableColumn<User, T> c = new TableColumn<>(name);
        c.setCellValueFactory(d -> new javafx.beans.property.SimpleObjectProperty<>(fn.apply(d.getValue())));
        return c;
    }
}
