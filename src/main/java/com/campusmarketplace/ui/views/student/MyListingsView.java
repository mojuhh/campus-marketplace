package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.*;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

/** UC10 – My Listings: edit price, withdraw (JavaFX). */
public class MyListingsView extends BorderPane implements StudentShellView.Refreshable {
    private final TableView<Listing> table = new TableView<>();
    private final TextField priceF = new TextField();
    private final Label noteLabel = new Label();

    public MyListingsView() {
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #f4f6fb;");

        TableColumn<Listing, Integer> idCol = col("ID", l -> l.getListingId());
        TableColumn<Listing, String>  ttCol = col("Title", Listing::getTitle);
        TableColumn<Listing, String>  prCol = col("Price", l -> "Rs " + l.getPrice());
        TableColumn<Listing, String>  stCol = col("Status", l -> l.getStatus().getLabel());
        table.getColumns().addAll(idCol, ttCol, prCol, stCol);
        FxForm.readOnlyTable(table);

        priceF.setPromptText("New price");
        Button saveBtn     = new Button("Save price");
        Button withdrawBtn = FxForm.dangerBtn("Withdraw listing");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldL, l) -> {
            if (l == null) return;
            priceF.setText(String.valueOf(l.getPrice()));
            boolean locked = !l.canEditPrice() || l.getStatus() == ListingStatus.RESERVED;
            priceF.setDisable(locked);
            saveBtn.setDisable(locked);
            noteLabel.setText(locked ? "Price locked: listing is " + l.getStatus().getLabel() + "." : "");
        });

        saveBtn.setOnAction(e -> {
            Listing l = table.getSelectionModel().getSelectedItem();
            if (l == null) return;
            try {
                int p = Integer.parseInt(priceF.getText().trim());
                if (p <= 0) throw new NumberFormatException();
                MarketplaceContext.getInstance().listings().editListing(l, l.getTitle(), l.getDescription(), p);
                refresh();
            } catch (NumberFormatException ex) { AlertHelper.error("Enter a valid price."); }
            catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        });

        withdrawBtn.setOnAction(e -> {
            Listing l = table.getSelectionModel().getSelectedItem();
            if (l == null) return;
            MarketplaceContext.getInstance().listings().removeListing(l);
            refresh();
        });

        HBox toolbar = new HBox(8, new Label("Price (Rs):"), priceF, saveBtn, withdrawBtn, noteLabel);
        toolbar.setPadding(new Insets(8));

        setCenter(table);
        setBottom(toolbar);
        refresh();
    }

    private <T> TableColumn<Listing, T> col(String name, java.util.function.Function<Listing, T> fn) {
        TableColumn<Listing, T> c = new TableColumn<>(name);
        c.setCellValueFactory(d -> new javafx.beans.property.SimpleObjectProperty<>(fn.apply(d.getValue())));
        return c;
    }

    @Override public void refresh() {
        MarketplaceContext ctx = MarketplaceContext.getInstance();
        Student me = ctx.auth().getCurrentStudent();
        List<Listing> mine = ctx.listings().getListingsBySeller(me);
        table.getItems().setAll(mine);
    }
}
