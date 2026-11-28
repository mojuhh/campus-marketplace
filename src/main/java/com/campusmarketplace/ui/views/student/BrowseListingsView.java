package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.bl.controller.ListingController;
import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.Category;
import com.campusmarketplace.bl.model.Condition;
import com.campusmarketplace.bl.model.Listing;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.ListingCard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

/** UC4 – Browse & filter listings (JavaFX). */
public class BrowseListingsView extends BorderPane implements StudentShellView.Refreshable {
    private final TextField keywordF = new TextField();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final ComboBox<String> conditionBox = new ComboBox<>();
    private final TextField maxPriceF = new TextField();
    private final FlowPane results = new FlowPane(10, 10);

    public BrowseListingsView() {
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #f4f6fb;");

        ListingController ctrl = MarketplaceContext.getInstance().listings();
        categoryBox.getItems().add("All");
        ctrl.getCategories().forEach(c -> categoryBox.getItems().add(c.getName()));
        categoryBox.getSelectionModel().selectFirst();

        conditionBox.getItems().add("All");
        for (Condition c : Condition.values()) conditionBox.getItems().add(c.getLabel());
        conditionBox.getSelectionModel().selectFirst();

        keywordF.setPromptText("Keyword...");
        keywordF.setPrefWidth(160);
        maxPriceF.setPromptText("Max price");
        maxPriceF.setPrefWidth(90);

        Button searchBtn = new Button("Search");
        searchBtn.setStyle("-fx-background-color: #2a5caa; -fx-text-fill: white;");
        searchBtn.setOnAction(e -> refresh());

        Button clearBtn = new Button("Clear");
        clearBtn.setOnAction(e -> {
            keywordF.clear();
            categoryBox.getSelectionModel().selectFirst();
            conditionBox.getSelectionModel().selectFirst();
            maxPriceF.clear();
            refresh();
        });

        keywordF.setOnAction(e -> refresh());
        keywordF.textProperty().addListener((obs, oldVal, newVal) -> refresh());
        categoryBox.setOnAction(e -> refresh());
        conditionBox.setOnAction(e -> refresh());
        maxPriceF.setOnAction(e -> refresh());

        HBox filterBar = new HBox(8,
                new Label("Keyword:"), keywordF,
                new Label("Category:"), categoryBox,
                new Label("Condition:"), conditionBox,
                new Label("Max Rs:"), maxPriceF,
                searchBtn, clearBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(8));
        filterBar.setStyle("-fx-background-color: white; -fx-background-radius: 6;");

        results.setPadding(new Insets(10));

        ScrollPane scroll = new ScrollPane(results);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #f4f6fb; -fx-background-color: #f4f6fb;");

        setTop(filterBar);
        setCenter(scroll);
        refresh();
    }

    @Override public void refresh() {
        results.getChildren().clear();
        Integer max = null;
        if (!maxPriceF.getText().isBlank()) {
            try {
                max = Integer.parseInt(maxPriceF.getText().trim());
                if (max <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                AlertHelper.error("Max price must be a positive number.");
                return;
            }
        }
        List<Listing> found = MarketplaceContext.getInstance().listings().searchActiveListings(
                keywordF.getText(),
                categoryBox.getValue(),
                conditionBox.getValue(),
                max);
        if (found.isEmpty()) {
            results.getChildren().add(new Label("No listings match your filters."));
        } else {
            for (Listing l : found) {
                results.getChildren().add(new ListingCard(l, this::openDetail));
            }
        }
    }

    private void openDetail(Listing l) {
        new ListingDetailView(l, getScene().getWindow()).show();
    }
}
