package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.*;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

/** UC7 – Checkout / Payment / Confirm / Rate (JavaFX). */
public class TransactionCheckoutView extends BorderPane implements StudentShellView.Refreshable {
    private final ComboBox<Listing>        reservedBox  = new ComboBox<>();
    private final ComboBox<Transaction>    rateBox      = new ComboBox<>();
    private final ComboBox<MeetupLocation> locationBox  = new ComboBox<>();
    private final RadioButton cashRadio   = new RadioButton("Cash on meetup");
    private final RadioButton onlineRadio = new RadioButton("Online payment");
    private final Label statusLabel = new Label("Select a reserved listing to begin.");
    private final Button scheduleBtn = FxForm.primaryBtn("Schedule meetup & pay");
    private final Button confirmBtn  = new Button("Confirm payment received (seller)");
    private final Button rateBtn     = new Button("Rate seller");
    private boolean hasStatusMessage = false;

    public TransactionCheckoutView() {
        setPadding(new Insets(16));
        setStyle("-fx-background-color: #f4f6fb;");

        var ctrl = MarketplaceContext.getInstance().listings();
        locationBox.getItems().addAll(ctrl.getMeetupLocations());
        locationBox.getSelectionModel().selectFirst();

        reservedBox.setPromptText("No reserved listings");
        reservedBox.setCellFactory(lv -> cell());
        reservedBox.setButtonCell(cell());
        reservedBox.setOnAction(e -> updateButtons());

        ToggleGroup payGroup = new ToggleGroup();
        cashRadio.setToggleGroup(payGroup);
        onlineRadio.setToggleGroup(payGroup);
        cashRadio.setSelected(true);
        HBox payRow = new HBox(12, cashRadio, onlineRadio);

        confirmBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill:white;");
        rateBox.setPromptText("No completed purchases to rate");
        rateBox.setCellFactory(lv -> txCell());
        rateBox.setButtonCell(txCell());
        rateBox.setOnAction(e -> rateBtn.setDisable(rateBox.getValue() == null));
        rateBtn.setDisable(true);

        GridPane form = FxForm.of(
                new String[]{"Reserved listing", "Meetup location", "Payment method"},
                new javafx.scene.Node[]{reservedBox, locationBox, payRow});

        GridPane rateForm = FxForm.of(
                new String[]{"Completed purchase"},
                new javafx.scene.Node[]{rateBox});

        VBox body = new VBox(12, form, scheduleBtn, confirmBtn, statusLabel,
                new Separator(),
                new Label("Rate Seller (UC8)") {{ setStyle("-fx-font-weight: bold; -fx-text-fill: #2a5caa;"); }},
                rateForm, rateBtn);
        setCenter(FxForm.centered(body));

        scheduleBtn.setOnAction(e -> {
            Listing l = reservedBox.getValue();
            if (l == null) { AlertHelper.error("No reserved listing available."); return; }
            PaymentMethod method = onlineRadio.isSelected() ? PaymentMethod.ONLINE : PaymentMethod.CASH;
            MarketplaceContext ctx = MarketplaceContext.getInstance();
            try {
                String msg = ctx.transactions().scheduleAndPay(
                        ctx.auth().getCurrentStudent(), l, locationBox.getValue(), method);
                statusLabel.setText(msg);
                hasStatusMessage = true;
            } catch (IllegalStateException ex) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Payment failed");
                alert.setContentText(ex.getMessage() + "\nRetry?");
                alert.showAndWait().ifPresent(r -> { if (r == ButtonType.OK) scheduleBtn.fire(); });
            } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        });

        confirmBtn.setOnAction(e -> {
            Listing l = reservedBox.getValue();
            if (l == null) { AlertHelper.error("No reserved listing available."); return; }
            try {
                MarketplaceContext ctx = MarketplaceContext.getInstance();
                ctx.transactions().confirmPaymentReceived(ctx.auth().getCurrentStudent(), l);
                statusLabel.setText("Payment confirmed. Listing marked Sold.");
                hasStatusMessage = true;
                refresh();
            } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        });

        rateBtn.setOnAction(e -> {
            Transaction tx = rateBox.getValue();
            if (tx == null) { AlertHelper.error("Select a completed purchase first."); return; }
            String sName = tx.getSeller() != null ? tx.getSeller().getName() : "the seller";
            RateSellerDialog dlg = new RateSellerDialog(sName, tx, getScene().getWindow());
            dlg.showAndWait();
            refresh();
        });

        refresh();
    }

    private ListCell<Listing> cell() {
        return new ListCell<>() {
            @Override protected void updateItem(Listing l, boolean empty) {
                super.updateItem(l, empty);
                setText(empty || l == null ? null : l.getTitle() + " (Rs " + l.getPrice() + ")");
            }
        };
    }

    private ListCell<Transaction> txCell() {
        return new ListCell<>() {
            @Override protected void updateItem(Transaction tx, boolean empty) {
                super.updateItem(tx, empty);
                if (empty || tx == null) { setText(null); return; }
                String title = tx.getListing() != null ? tx.getListing().getTitle() : "Item";
                String seller = tx.getSeller() != null ? tx.getSeller().getName() : "Seller";
                setText(title + " — Seller: " + seller + " (Rs " + tx.getAgreedPrice() + ")");
            }
        };
    }

    @Override public void refresh() {
        MarketplaceContext ctx = MarketplaceContext.getInstance();
        Listing keep = reservedBox.getValue();
        List<Listing> reserved = ctx.listings().getReservedListings();
        reservedBox.getItems().setAll(reserved);
        Listing match = keep == null ? null : reserved.stream()
                .filter(l -> l.getListingId() == keep.getListingId())
                .findFirst()
                .orElse(null);
        if (match != null) {
            reservedBox.setValue(match);
        } else if (!reserved.isEmpty()) {
            reservedBox.getSelectionModel().selectFirst();
        } else {
            reservedBox.getSelectionModel().clearSelection();
            reservedBox.setValue(null);
        }

        Student me = ctx.auth().getCurrentStudent();
        List<Transaction> toRate = ctx.transactions().getCompletedPurchasesToRate(me);
        rateBox.getItems().setAll(toRate);
        if (!toRate.isEmpty()) {
            rateBox.getSelectionModel().selectFirst();
            rateBtn.setDisable(false);
        } else {
            rateBox.getSelectionModel().clearSelection();
            rateBox.setValue(null);
            rateBtn.setDisable(true);
        }
        updateButtons();
    }

    private void updateButtons() {
        Listing selected = reservedBox.getValue();
        if (selected == null) {
            scheduleBtn.setDisable(true);
            confirmBtn.setDisable(true);
            if (!hasStatusMessage) {
                statusLabel.setText("No reserved listings available for checkout.");
            }
            return;
        }
        Student me = MarketplaceContext.getInstance().auth().getCurrentStudent();
        boolean isSeller = me != null && selected.getSeller() != null
                && selected.getSeller().getUserId() == me.getUserId();
        scheduleBtn.setDisable(isSeller);
        confirmBtn.setDisable(!isSeller);
    }
}
