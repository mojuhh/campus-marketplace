package com.campusmarketplace.ui.views.admin;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.*;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

/** UC11 – Reports dashboard: view and resolve reports (JavaFX). */
public class ReportsDashboardView extends BorderPane {
    private final TableView<Report> table = new TableView<>();

    public ReportsDashboardView() {
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #f4f6fb;");

        TableColumn<Report, Integer> idCol  = col("ID",       r -> r.getReportId());
        TableColumn<Report, String>  tgCol  = col("Target",   Report::getTarget);
        TableColumn<Report, String>  rsCol  = col("Reason",   r -> r.getReason().getLabel());
        TableColumn<Report, String>  rpCol  = col("Reporter", r -> r.getReporter() != null ? r.getReporter().getName() : "");
        TableColumn<Report, String>  stCol  = col("Status",   r -> r.getStatus().getLabel());
        table.getColumns().addAll(idCol, tgCol, rsCol, rpCol, stCol);
        FxForm.readOnlyTable(table);

        ComboBox<String> actionBox = new ComboBox<>();
        actionBox.getItems().addAll("Dismiss", "Remove listing", "Warn user");
        actionBox.getSelectionModel().selectFirst();

        Button applyBtn = FxForm.primaryBtn("Apply decision");
        applyBtn.setOnAction(e -> {
            Report r = table.getSelectionModel().getSelectedItem();
            if (r == null) { AlertHelper.error("Select a report first."); return; }
            ActionType type = switch (actionBox.getValue()) {
                case "Remove listing" -> ActionType.REMOVE_LISTING;
                case "Warn user"      -> ActionType.WARN_USER;
                default               -> ActionType.DISMISS;
            };
            try {
                MarketplaceContext ctx = MarketplaceContext.getInstance();
                ctx.admin().applyReportDecision(
                        (Admin) ctx.auth().getCurrentUser(), r, type,
                        "Moderation: " + actionBox.getValue());
                refresh();
            } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        });

        HBox toolbar = new HBox(8, new Label("Decision:"), actionBox, applyBtn);
        toolbar.setPadding(new Insets(8));

        setCenter(table);
        setBottom(toolbar);
        refresh();
    }

    private void refresh() {
        List<Report> all = MarketplaceContext.getInstance().admin().getAllReports();
        table.getItems().setAll(all);
    }

    private <T> TableColumn<Report, T> col(String name, java.util.function.Function<Report, T> fn) {
        TableColumn<Report, T> c = new TableColumn<>(name);
        c.setCellValueFactory(d -> new javafx.beans.property.SimpleObjectProperty<>(fn.apply(d.getValue())));
        return c;
    }
}
