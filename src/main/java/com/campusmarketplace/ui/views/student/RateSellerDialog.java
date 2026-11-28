package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.Transaction;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import com.campusmarketplace.ui.components.StarRating;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

/** UC8 – Rate seller 1-5 stars (JavaFX). */
public class RateSellerDialog extends Stage {
    public RateSellerDialog(String sellerName, Transaction tx, Window owner) {
        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Rate " + sellerName);

        StarRating stars = new StarRating();
        TextArea commentF = new TextArea();
        commentF.setPromptText("Optional comment...");
        commentF.setPrefRowCount(3);

        Button submitBtn = FxForm.primaryBtn("Submit rating");
        submitBtn.setOnAction(e -> {
            if (stars.getRating() == 0) { AlertHelper.error("Please choose 1-5 stars."); return; }
            try {
                MarketplaceContext ctx = MarketplaceContext.getInstance();
                ctx.transactions().rateSeller(ctx.auth().getCurrentStudent(), tx, stars.getRating(), commentF.getText());
                AlertHelper.info("Thanks! You rated " + sellerName + " " + stars.getRating() + "/5.");
                close();
            } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        });

        GridPane form = FxForm.of(
                new String[]{"Rating", "Comment"},
                new javafx.scene.Node[]{stars, new ScrollPane(commentF)});

        VBox root = new VBox(12, form, submitBtn);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #f4f6fb;");
        setScene(new Scene(root));
        sizeToScene();
    }
}
