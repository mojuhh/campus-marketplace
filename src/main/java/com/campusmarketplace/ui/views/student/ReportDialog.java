package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.*;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

/** UC9 – Report a listing or user (JavaFX). */
public class ReportDialog extends Stage {
    public ReportDialog(Listing targetListing, User targetUser, Window owner) {
        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Report");

        String targetLabel = targetListing != null ? "Listing: " + targetListing.getTitle()
                : (targetUser != null ? "User: " + targetUser.getName() : "Unknown");

        ComboBox<ReportReason> reasonBox = new ComboBox<>();
        reasonBox.getItems().addAll(ReportReason.values());
        reasonBox.getSelectionModel().selectFirst();

        TextArea detailsF = new TextArea(); detailsF.setPromptText("Details..."); detailsF.setPrefRowCount(3);
        TextField shotF = new TextField(); shotF.setEditable(false);
        Button pickBtn = new Button("Attach screenshot...");
        pickBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
            java.io.File f = fc.showOpenDialog(this);
            if (f != null) shotF.setText(f.getAbsolutePath());
        });
        HBox shotRow = new HBox(6, shotF, pickBtn);
        HBox.setHgrow(shotF, Priority.ALWAYS);

        GridPane form = FxForm.of(
                new String[]{"Reason", "Details", "Screenshot"},
                new javafx.scene.Node[]{reasonBox, new ScrollPane(detailsF), shotRow});

        Button submitBtn = FxForm.primaryBtn("Submit report");
        submitBtn.setOnAction(e -> {
            try {
                MarketplaceContext ctx = MarketplaceContext.getInstance();
                Report r = ctx.admin().fileReport(ctx.auth().getCurrentStudent(), targetListing, targetUser,
                        reasonBox.getValue(), detailsF.getText());
                if (!shotF.getText().isBlank()) r.attachScreenshot(shotF.getText());
                AlertHelper.info("Report submitted. Thank you.");
                close();
            } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        });

        VBox root = new VBox(12,
                new Label("Reporting: " + targetLabel) {{ setStyle("-fx-font-weight:bold;"); }},
                form, submitBtn);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #f4f6fb;");
        setScene(new Scene(root));
        sizeToScene();
    }
}
