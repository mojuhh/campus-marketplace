package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.*;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

/** UC3 – Create listing (JavaFX). */
public class CreateListingView extends VBox {
    public CreateListingView(Runnable onCreated) {
        setSpacing(10);
        setPadding(new Insets(16));
        setStyle("-fx-background-color: #f4f6fb;");

        var ctrl = MarketplaceContext.getInstance().listings();
        TextField titleF = new TextField(); titleF.setPromptText("Item title");
        TextField priceF = new TextField(); priceF.setPromptText("Price in Rs");
        ComboBox<Category> catBox = new ComboBox<>();
        catBox.getItems().addAll(ctrl.getCategories());
        catBox.getSelectionModel().selectFirst();
        ComboBox<Condition> condBox = new ComboBox<>();
        condBox.getItems().addAll(Condition.values());
        condBox.getSelectionModel().selectFirst();
        ComboBox<MeetupLocation> locBox = new ComboBox<>();
        locBox.getItems().addAll(ctrl.getMeetupLocations());
        locBox.getSelectionModel().selectFirst();
        TextArea descF = new TextArea(); descF.setPromptText("Description"); descF.setPrefRowCount(3);

        Label imageInfo = new Label("No images selected (max 5, 5 MB each)");
        java.util.List<java.io.File> images = new java.util.ArrayList<>();
        HBox previewStrip = new HBox(8);
        previewStrip.setPadding(new Insets(4, 0, 0, 0));

        Runnable updatePreviews = () -> {
            previewStrip.getChildren().clear();
            for (java.io.File f : new java.util.ArrayList<>(images)) {
                try {
                    javafx.scene.image.Image fxImg = new javafx.scene.image.Image(f.toURI().toString(), 55, 55, true, true);
                    javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(fxImg);
                    iv.setFitWidth(55);
                    iv.setFitHeight(55);
                    iv.setPreserveRatio(true);

                    Button removeBtn = new Button("×");
                    removeBtn.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 10px; -fx-padding: 1 5 1 5; -fx-background-radius: 10;");
                    removeBtn.setOnAction(ev -> {
                        images.remove(f);
                        if (images.isEmpty()) {
                            imageInfo.setText("No images selected (max 5, 5 MB each)");
                        } else {
                            imageInfo.setText(images.size() + " image(s) selected");
                        }
                        previewStrip.getChildren().clear();
                        for (javafx.scene.Node n : previewStrip.getChildren()) {}
                    });

                    StackPane thumbCard = new StackPane(iv, removeBtn);
                    StackPane.setAlignment(removeBtn, javafx.geometry.Pos.TOP_RIGHT);
                    thumbCard.setPrefSize(55, 55);
                    thumbCard.setStyle("-fx-border-color: #cbd5e1; -fx-border-radius: 4; -fx-background-color: white;");

                    removeBtn.setOnAction(ev -> {
                        images.remove(f);
                        if (images.isEmpty()) {
                            imageInfo.setText("No images selected (max 5, 5 MB each)");
                        } else {
                            imageInfo.setText(images.size() + " image(s) selected");
                        }
                        previewStrip.getChildren().remove(thumbCard);
                    });

                    previewStrip.getChildren().add(thumbCard);
                } catch (Exception ignored) {}
            }
            if (images.isEmpty()) {
                imageInfo.setText("No images selected (max 5, 5 MB each)");
            } else {
                imageInfo.setText(images.size() + " image(s) selected");
            }
        };

        Button pickImgs = new Button("Add images...");
        pickImgs.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Select images");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
            java.util.List<java.io.File> chosen = fc.showOpenMultipleDialog(getScene().getWindow());
            if (chosen == null) return;
            for (java.io.File f : chosen) {
                if (images.size() >= Listing.MAX_IMAGES) { AlertHelper.error("Max 5 images allowed."); break; }
                if (f.length() > ListingImage.MAX_SIZE_BYTES) { AlertHelper.error(f.getName() + " exceeds 5 MB."); continue; }
                if (!images.contains(f)) {
                    images.add(f);
                }
            }
            updatePreviews.run();
        });

        VBox imageUploadBox = new VBox(4, new HBox(8, pickImgs, imageInfo), previewStrip);

        GridPane form = FxForm.of(
                new String[]{"Title", "Category", "Condition", "Price (Rs)", "Meetup location", "Description", "Images"},
                new javafx.scene.Node[]{titleF, catBox, condBox, priceF, locBox, new ScrollPane(descF), imageUploadBox});

        Button publishBtn = FxForm.primaryBtn("Publish listing");
        publishBtn.setMaxWidth(Double.MAX_VALUE);
        publishBtn.setOnAction(e -> {
            int p;
            try { p = Integer.parseInt(priceF.getText().trim()); if (p <= 0) throw new NumberFormatException(); }
            catch (NumberFormatException ex) { AlertHelper.error("Enter a valid positive price."); return; }
            try {
                MarketplaceContext ctx = MarketplaceContext.getInstance();
                ctx.listings().createListing(ctx.auth().getCurrentStudent(), titleF.getText(),
                        catBox.getValue(), condBox.getValue(), p, locBox.getValue(), descF.getText(), images);
                titleF.clear(); priceF.clear(); descF.clear(); images.clear();
                previewStrip.getChildren().clear();
                imageInfo.setText("No images selected (max 5, 5 MB each)");
                onCreated.run();
                AlertHelper.info("Listing published!");
            } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        });

        getChildren().addAll(new Label("New Listing") {{
            setStyle("-fx-font-size:16; -fx-font-weight:bold; -fx-text-fill:#2a5caa;");
        }}, form, publishBtn);
    }
}
