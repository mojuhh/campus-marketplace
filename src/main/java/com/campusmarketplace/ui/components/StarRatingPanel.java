package com.campusmarketplace.ui.components;

import java.awt.FlowLayout;
import javax.swing.*;

/** Clickable 1-5 star selector. */
public class StarRatingPanel extends JPanel {
    private final JButton[] stars = new JButton[5];
    private int rating = 0;

    public StarRatingPanel() {
        setLayout(new FlowLayout(FlowLayout.LEFT));
        for (int i = 0; i < 5; i++) {
            final int value = i + 1;
            stars[i] = new JButton("\u2606");
            stars[i].setFocusPainted(false);
            stars[i].addActionListener(e -> setRating(value));
            add(stars[i]);
        }
    }

    public void setRating(int r) {
        rating = r;
        for (int i = 0; i < 5; i++) stars[i].setText(i < r ? "\u2605" : "\u2606");
    }

    public int getRating() { return rating; }
}
