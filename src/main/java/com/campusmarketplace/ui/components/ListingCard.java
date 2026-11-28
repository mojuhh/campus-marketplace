package com.campusmarketplace.ui.components;

import com.campusmarketplace.bl.model.Listing;
import com.campusmarketplace.bl.model.ListingImage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import java.io.InputStream;
import java.util.function.Consumer;

/** JavaFX card for a single listing in the Browse grid. */
public class ListingCard extends VBox {
    public ListingCard(Listing l, Consumer<Listing> onView) {
        setSpacing(6);
        setPadding(new Insets(10));
        setPrefWidth(210);
        setPrefHeight(270);
        setStyle("-fx-border-color: #cccccc; -fx-border-radius: 6; -fx-background-color: white; -fx-background-radius: 6;");

        // Top image thumbnail container
        StackPane imageContainer = new StackPane();
        imageContainer.setPrefSize(190, 120);
        imageContainer.setMinSize(190, 120);
        imageContainer.setMaxSize(190, 120);
        imageContainer.setStyle("-fx-background-color: #edf2f7; -fx-background-radius: 4;");
        imageContainer.setAlignment(Pos.CENTER);

        boolean imageLoaded = false;
        if (!l.getImages().isEmpty()) {
            for (ListingImage img : l.getImages()) {
                if (img.hasData()) {
                    try (InputStream stream = img.openStream()) {
                        if (stream != null) {
                            Image fxImg = new Image(stream, 190, 120, true, true);
                            if (!fxImg.isError()) {
                                ImageView iv = new ImageView(fxImg);
                                iv.setFitWidth(190);
                                iv.setFitHeight(120);
                                iv.setPreserveRatio(true);
                                iv.setSmooth(true);
                                imageContainer.getChildren().add(iv);
                                imageLoaded = true;
                                break;
                            }
                        }
                    } catch (Exception ignored) {}
                }
            }
        }

        if (!imageLoaded) {
            String catName = l.getCategory() != null ? l.getCategory().getName() : "Item";
            Label placeholder = new Label("📷 " + catName);
            placeholder.setStyle("-fx-font-size: 13px; -fx-text-fill: #718096; -fx-font-weight: bold;");
            imageContainer.getChildren().add(placeholder);
        }

        String catName = l.getCategory() != null ? l.getCategory().getName() : "Other";
        String sellerName = l.getSeller() != null ? l.getSeller().getName() : "Unknown";

        Label title = new Label(l.getTitle());
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 13;");
        title.setWrapText(true);
        title.setMaxHeight(36);

        Label meta = new Label(catName + " \u2022 " + l.getCondition().getLabel() + "\nSeller: " + sellerName);
        meta.setStyle("-fx-font-size: 11; -fx-text-fill: #555;");
        meta.setWrapText(true);

        Label price = new Label("Rs " + String.format("%,d", l.getPrice()));
        price.setStyle("-fx-font-weight: bold; -fx-font-size: 15; -fx-text-fill: #2a5caa;");

        Button view = FxForm.primaryBtn("View details");
        view.setMaxWidth(Double.MAX_VALUE);
        view.setOnAction(e -> onView.accept(l));

        getChildren().addAll(imageContainer, title, meta, price, view);
    }
}
