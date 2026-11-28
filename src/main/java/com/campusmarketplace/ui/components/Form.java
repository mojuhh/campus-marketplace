package com.campusmarketplace.ui.components;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Small layout helpers shared by all views. */
public final class Form {
    private Form() { }

    public static JPanel of(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0; p.add(new JLabel(labels[i]), g);
            g.gridx = 1; g.weightx = 1; p.add(fields[i], g);
        }
        return p;
    }

    public static JPanel centered(JComponent c) {
        JPanel p = new JPanel(new GridBagLayout());
        p.add(c);
        return p;
    }

    public static DefaultTableModel readOnlyModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JPanel buttons(JButton... bs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : bs) p.add(b);
        return p;
    }
}
