package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.*;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

/** UC6 – Accept / Reject offers (JavaFX). */
public class OffersView extends BorderPane implements StudentShellView.Refreshable {
    private final TableView<Offer> table = new TableView<>();

    public OffersView() {
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #f4f6fb;");

        TableColumn<Offer, String> listCol  = col("Listing", o -> o.getListing().getTitle());
        TableColumn<Offer, String> buyerCol = col("Buyer",   o -> o.getBuyer().getName());
        TableColumn<Offer, String> amtCol   = col("Amount",  o -> "Rs " + o.getAmount());
        TableColumn<Offer, String> stCol    = col("Status",  o -> o.getStatus().getLabel());
        table.getColumns().addAll(listCol, buyerCol, amtCol, stCol);
        FxForm.readOnlyTable(table);

        Button acceptBtn = FxForm.primaryBtn("Accept");
        Button rejectBtn = FxForm.dangerBtn("Reject");

        acceptBtn.setOnAction(e -> handleAction(true));
        rejectBtn.setOnAction(e -> handleAction(false));

        HBox toolbar = new HBox(8, acceptBtn, rejectBtn);
        toolbar.setPadding(new Insets(8));

        setCenter(table);
        setBottom(toolbar);
        refresh();
    }

    private void handleAction(boolean accept) {
        Offer o = table.getSelectionModel().getSelectedItem();
        if (o == null) { AlertHelper.error("Select an offer first."); return; }
        MarketplaceContext ctx = MarketplaceContext.getInstance();
        Student me = ctx.auth().getCurrentStudent();
        try {
            if (accept) ctx.offers().acceptOffer(me, o);
            else        ctx.offers().rejectOffer(me, o);
            refresh();
        } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
    }

    private <T> TableColumn<Offer, T> col(String name, java.util.function.Function<Offer, T> fn) {
        TableColumn<Offer, T> c = new TableColumn<>(name);
        c.setCellValueFactory(d -> new javafx.beans.property.SimpleObjectProperty<>(fn.apply(d.getValue())));
        return c;
    }

    @Override public void refresh() {
        MarketplaceContext ctx = MarketplaceContext.getInstance();
        Student me = ctx.auth().getCurrentStudent();
        List<Offer> offers = ctx.offers().getAllOffersForUser(me);
        table.getItems().setAll(offers);
    }
}
