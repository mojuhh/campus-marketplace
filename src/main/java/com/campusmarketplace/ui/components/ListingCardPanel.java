package com.campusmarketplace.ui.components;

import com.campusmarketplace.bl.model.Listing;
import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;

public class ListingCardPanel extends JPanel {
    public ListingCardPanel(Listing l, Consumer<Listing> onView) {
        setLayout(new BorderLayout(4, 4));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        setPreferredSize(new Dimension(210, 150));

        String catName = l.getCategory() != null ? l.getCategory().getName() : "Other";
        String sellerName = l.getSeller() != null ? l.getSeller().getName() : "Unknown";
        JLabel title = new JLabel("<html><b>" + l.getTitle() + "</b></html>");
        JLabel meta = new JLabel("<html>" + catName + " \u2022 " + l.getCondition().getLabel() + "<br>Seller: " + sellerName + "</html>");
        JLabel price = new JLabel("Rs " + String.format("%,d", l.getPrice()));
        price.setFont(price.getFont().deriveFont(Font.BOLD, 16f));
        JButton view = new JButton("View");
        view.addActionListener(e -> onView.accept(l));

        add(title, BorderLayout.NORTH);
        JPanel mid = new JPanel(new GridLayout(2, 1));
        mid.setOpaque(false);
        mid.add(meta);
        mid.add(price);
        add(mid, BorderLayout.CENTER);
        add(view, BorderLayout.SOUTH);
    }
}
