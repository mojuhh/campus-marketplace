package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.bl.controller.MarketplaceContext;
import com.campusmarketplace.bl.model.*;
import com.campusmarketplace.ui.components.AlertHelper;
import com.campusmarketplace.ui.components.FxForm;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

/** UC5 – Buyer-Seller messaging (JavaFX). */
public class MessagesView extends BorderPane implements StudentShellView.Refreshable {
    private final ListView<Conversation> convList = new ListView<>();
    private final TextArea historyArea = new TextArea();
    private final TextField inputField = new TextField();

    public MessagesView() {
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #f4f6fb;");
        historyArea.setEditable(false);
        historyArea.setWrapText(true);

        convList.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Conversation c, boolean empty) {
                super.updateItem(c, empty);
                if (empty || c == null) { setText(null); return; }
                Student me = MarketplaceContext.getInstance().auth().getCurrentStudent();
                Student seller = c.getListing() != null ? c.getListing().getSeller() : null;
                Student other = (me != null && seller != null && seller.getUserId() == me.getUserId())
                        ? c.getBuyer()
                        : seller;
                String otherName = other != null ? other.getName() : "Unknown";
                String title = c.getListing() != null ? c.getListing().getTitle() : "";
                setText(otherName + " (" + title + ")");
            }
        });
        convList.setPrefWidth(230);
        convList.getSelectionModel().selectedItemProperty().addListener((obs, old, c) -> renderHistory(c));

        Button sendBtn = new Button("Send");
        sendBtn.setStyle("-fx-background-color: #2a5caa; -fx-text-fill: white;");
        Button reportUserBtn = FxForm.dangerBtn("Report user");
        reportUserBtn.setOnAction(e -> {
            Conversation c = convList.getSelectionModel().getSelectedItem();
            if (c == null) { AlertHelper.error("Select a conversation first."); return; }
            Student me = MarketplaceContext.getInstance().auth().getCurrentStudent();
            Student seller = c.getListing() != null ? c.getListing().getSeller() : null;
            Student other = (me != null && seller != null && seller.getUserId() == me.getUserId())
                    ? c.getBuyer()
                    : seller;
            if (other == null) { AlertHelper.error("Could not identify the other user."); return; }
            new ReportDialog(null, other, getScene().getWindow()).show();
        });
        HBox bottom = new HBox(6, inputField, sendBtn, reportUserBtn);
        bottom.setPadding(new Insets(6, 0, 0, 0));
        HBox.setHgrow(inputField, Priority.ALWAYS);

        VBox right = new VBox(6, historyArea, bottom);
        VBox.setVgrow(historyArea, Priority.ALWAYS);
        right.setPadding(new Insets(0, 0, 0, 8));

        setLeft(convList);
        setCenter(right);

        Runnable doSend = () -> {
            Conversation c = convList.getSelectionModel().getSelectedItem();
            if (c == null) { AlertHelper.error("Select a conversation first."); return; }
            try {
                MarketplaceContext ctx = MarketplaceContext.getInstance();
                ctx.messaging().sendMessage(c, ctx.auth().getCurrentStudent(), inputField.getText());
                renderHistory(c);
                inputField.clear();
            } catch (RuntimeException ex) { AlertHelper.error(ex.getMessage()); }
        };
        sendBtn.setOnAction(e -> doSend.run());
        inputField.setOnAction(e -> doSend.run());
        refresh();
    }

    private void renderHistory(Conversation c) {
        if (c == null) { historyArea.clear(); return; }
        StringBuilder sb = new StringBuilder();
        for (Message m : c.getHistory())
            sb.append(m.getSender().getName()).append(": ").append(m.getText()).append('\n');
        historyArea.setText(sb.toString());
    }

    @Override public void refresh() {
        Conversation keep = convList.getSelectionModel().getSelectedItem();
        MarketplaceContext ctx = MarketplaceContext.getInstance();
        Student me = ctx.auth().getCurrentStudent();
        List<Conversation> list = ctx.messaging().getConversationsFor(me);
        convList.getItems().setAll(list);
        if (keep != null) {
            list.stream().filter(c -> c.getConversationId() == keep.getConversationId())
                .findFirst().ifPresent(c -> convList.getSelectionModel().select(c));
        }
    }
}
