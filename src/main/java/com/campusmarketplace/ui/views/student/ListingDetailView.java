package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.*;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.*;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Listing detail dialog (JavaFX). */
public class ListingDetailView extends Stage {
    public ListingDetailView(Listing l, Window owner) {
        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle(l.getTitle());
        setMinWidth(460);

        String catName    = l.getCategory()   != null ? l.getCategory().getName()    : "Other";
        String sellerName = l.getSeller()      != null ? l.getSeller().getName()      : "Unknown";
        String sellerText = sellerName;
        if (l.getSeller() != null) {
            int count = l.getSeller().getRatingCount();
            sellerText = count > 0
                    ? String.format("%s (\u2605 %.1f / 5, %d review%s)", sellerName, l.getSeller().getAverageRating(), count, count == 1 ? "" : "s")
                    : sellerName + " (No ratings yet)";
        }
        String location   = l.getMeetupLocation() != null ? l.getMeetupLocation().getName() : "TBD";

        // Image Gallery Box
        VBox galleryBox = new VBox(6);
        galleryBox.setAlignment(Pos.CENTER);

        StackPane mainImgPane = new StackPane();
        mainImgPane.setPrefSize(420, 220);
        mainImgPane.setMinSize(420, 220);
        mainImgPane.setMaxSize(420, 220);
        mainImgPane.setStyle("-fx-background-color: #e2e8f0; -fx-background-radius: 6;");
        mainImgPane.setAlignment(Pos.CENTER);

        ImageView mainView = new ImageView();
        mainView.setFitWidth(420);
        mainView.setFitHeight(220);
        mainView.setPreserveRatio(true);
        mainView.setSmooth(true);
        mainImgPane.getChildren().add(mainView);

        HBox thumbStrip = new HBox(8);
        thumbStrip.setAlignment(Pos.CENTER);

        List<Image> loadedImages = new ArrayList<>();
        for (ListingImage img : l.getImages()) {
            if (img.hasData()) {
                try (InputStream stream = img.openStream()) {
                    if (stream != null) {
                        Image fxImg = new Image(stream);
                        if (!fxImg.isError()) {
                            loadedImages.add(fxImg);
                        }
                    }
                } catch (Exception ignored) {}
            }
        }

        if (!loadedImages.isEmpty()) {
            mainView.setImage(loadedImages.get(0));
            if (loadedImages.size() > 1) {
                for (Image fxImg : loadedImages) {
                    ImageView thumb = new ImageView(fxImg);
                    thumb.setFitWidth(50);
                    thumb.setFitHeight(40);
                    thumb.setPreserveRatio(true);
                    thumb.setSmooth(true);
                    StackPane thumbWrapper = new StackPane(thumb);
                    thumbWrapper.setPrefSize(54, 44);
                    thumbWrapper.setStyle("-fx-border-color: #cbd5e1; -fx-border-radius: 4; -fx-cursor: hand; -fx-background-color: white;");
                    thumbWrapper.setOnMouseClicked(e -> {
                        mainView.setImage(fxImg);
                        thumbStrip.getChildren().forEach(node -> node.setStyle("-fx-border-color: #cbd5e1; -fx-border-radius: 4; -fx-cursor: hand; -fx-background-color: white;"));
                        thumbWrapper.setStyle("-fx-border-color: #2a5caa; -fx-border-width: 2; -fx-border-radius: 4; -fx-cursor: hand; -fx-background-color: white;");
                    });
                    thumbStrip.getChildren().add(thumbWrapper);
                }
                // highlight first
                if (!thumbStrip.getChildren().isEmpty()) {
                    thumbStrip.getChildren().get(0).setStyle("-fx-border-color: #2a5caa; -fx-border-width: 2; -fx-border-radius: 4; -fx-cursor: hand; -fx-background-color: white;");
                }
            }
            galleryBox.getChildren().add(mainImgPane);
            if (loadedImages.size() > 1) {
                galleryBox.getChildren().add(thumbStrip);
            }
        } else {
            Label noImg = new Label("📷 No photos uploaded for this listing (" + catName + ")");
            noImg.setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px; -fx-font-weight: bold;");
            mainImgPane.setPrefHeight(90);
            mainImgPane.setMinHeight(90);
            mainImgPane.setMaxHeight(90);
            mainImgPane.getChildren().setAll(noImg);
            galleryBox.getChildren().add(mainImgPane);
        }

        GridPane info = FxForm.of(
                new String[]{"Price", "Category", "Condition", "Seller", "Status", "Location", "Description"},
                new javafx.scene.Node[]{
                        new Label("Rs " + String.format("%,d", l.getPrice())) {{
                            setStyle("-fx-font-weight:bold; -fx-font-size:16; -fx-text-fill:#2a5caa;");
                        }},
                        new Label(catName),
                        new Label(l.getCondition().getLabel()),
                        new Label(sellerText),
                        new Label(l.getStatus().getLabel()),
                        new Label(location),
                        new Label(l.getDescription() != null ? l.getDescription() : "") {{ setWrapText(true); }}
                });

        Student me = MarketplaceContext.getInstance().auth().getCurrentStudent();
        boolean own = me != null && l.getSeller() != null && me.getUserId() == l.getSeller().getUserId();

        Button offerBtn      = new Button("Make offer");
        Button msgBtn        = new Button("Message seller");
        Button reportBtn     = FxForm.dangerBtn("Report listing");
        Button reportUserBtn = FxForm.dangerBtn("Report seller");

        offerBtn.setDisable(own || !l.isActive());
        msgBtn.setDisable(own);
        reportBtn.setDisable(own);
        reportUserBtn.setDisable(own || l.getSeller() == null);

        offerBtn.setOnAction(e -> {
            TextInputDialog d = new TextInputDialog();
            d.setTitle("Make offer");
            d.setHeaderText("Your offer (Rs). Minimum: Rs " + l.minimumOffer());
            d.setContentText("Amount:");
            d.showAndWait().ifPresent(s -> {
                try {
                    int amt = Integer.parseInt(s.trim());
                    MarketplaceContext.getInstance().offers().makeOffer(me, l, amt);
                    AlertHelper.info("Offer sent to " + sellerName + ".");
                    close();
                } catch (NumberFormatException ex) {
                    AlertHelper.error("Enter a valid number.");
                } catch (RuntimeException ex) {
                    AlertHelper.error(ex.getMessage());
                }
            });
        });

        msgBtn.setOnAction(e -> {
            try {
                MarketplaceContext.getInstance().messaging().startOrGetConversation(me, l);
                AlertHelper.info("Conversation started. Open the Messages tab.");
                close();
            } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        });

        reportBtn.setOnAction(e -> new ReportDialog(l, null, this).show());
        reportUserBtn.setOnAction(e -> new ReportDialog(null, l.getSeller(), this).show());

        VBox root = new VBox(14, galleryBox, info, FxForm.buttons(offerBtn, msgBtn, reportBtn, reportUserBtn));
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #f4f6fb;");

        ScrollPane sp = new ScrollPane(root);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: #f4f6fb; -fx-background-color: #f4f6fb;");

        setScene(new javafx.scene.Scene(sp, 480, 620));
    }
}
