package com.campusmarketplace.ui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.Node;

/** JavaFX layout helpers shared by all views. */
public final class FxForm {
    private FxForm() { }

    /** Two-column label/field grid. */
    public static GridPane of(String[] labels, Node[] fields) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        for (int i = 0; i < labels.length; i++) {
            Label lbl = new Label(labels[i] + ":");
            lbl.setStyle("-fx-font-weight: bold;");
            grid.add(lbl, 0, i);
            grid.add(fields[i], 1, i);
        }
        return grid;
    }

    /** Row of buttons. */
    public static HBox buttons(Button... bs) {
        HBox box = new HBox(8);
        box.setPadding(new Insets(8, 0, 0, 0));
        for (Button b : bs) box.getChildren().add(b);
        return box;
    }

    /** Centre a node inside a VBox. */
    public static VBox centered(Node child) {
        VBox box = new VBox(child);
        box.setAlignment(javafx.geometry.Pos.CENTER);
        box.setPadding(new Insets(20));
        return box;
    }

    /** Makes a TableView non-editable and fills its width. */
    public static <T> TableView<T> readOnlyTable(TableView<T> table) {
        table.setEditable(false);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return table;
    }

    /** Styled primary button. */
    public static Button primaryBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #2a5caa; -fx-text-fill: white; -fx-font-weight: bold;");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    /** Styled danger button. */
    public static Button dangerBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white;");
        return b;
    }
}
