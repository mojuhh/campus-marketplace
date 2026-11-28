package com.campusmarketplace.ui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

/** Clickable 1-5 star selector. */
public class StarRating extends HBox {
    private int rating = 0;
    private final Button[] stars = new Button[5];

    public StarRating() {
        setSpacing(4);
        setPadding(new Insets(2));
        for (int i = 0; i < 5; i++) {
            final int value = i + 1;
            stars[i] = new Button("\u2606");
            stars[i].setStyle("-fx-font-size: 18; -fx-background-color: transparent; -fx-cursor: hand;");
            stars[i].setOnAction(e -> setRating(value));
            getChildren().add(stars[i]);
        }
    }

    public void setRating(int r) {
        rating = r;
        for (int i = 0; i < 5; i++) {
            stars[i].setText(i < r ? "\u2605" : "\u2606");
            stars[i].setStyle("-fx-font-size: 18; -fx-background-color: transparent; -fx-cursor: hand; -fx-text-fill: " + (i < r ? "#f39c12" : "#aaa") + ";");
        }
    }

    public int getRating() { return rating; }
}
