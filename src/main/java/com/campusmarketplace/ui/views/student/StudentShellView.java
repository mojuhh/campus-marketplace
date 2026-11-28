package com.campusmarketplace.ui.views.student;

import com.campusmarketplace.ui.navigation.SceneNavigator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class StudentShellView extends BorderPane {

    /** Views that reload their data each time their tab is shown. */
    public interface Refreshable { void refresh(); }

    public StudentShellView(String name, SceneNavigator nav) {
        setStyle("-fx-background-color: #f4f6fb;");

        // ── Top bar ───────────────────────────────────────────────
        Label hi = new Label("Welcome, " + name);
        hi.setFont(Font.font("System", FontWeight.BOLD, 15));
        hi.setStyle("-fx-text-fill: #2a5caa;");
        Button logout = new Button("Log out");
        logout.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white;");
        logout.setOnAction(e -> nav.logout());

        HBox topBar = new HBox(hi, new Region(), logout);
        HBox.setHgrow(topBar.getChildren().get(1), Priority.ALWAYS);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 16, 10, 16));
        topBar.setStyle("-fx-background-color: white; -fx-effect: dropshadow(gaussian, #ccc, 6, 0, 0, 2);");
        setTop(topBar);

        // ── Tabs ──────────────────────────────────────────────────
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: #f4f6fb;");

        MyListingsView mine = new MyListingsView();

        Tab browseTab       = tab("Browse",        new BrowseListingsView());
        Tab sellTab         = tab("Sell an item",   new CreateListingView(mine::refresh));
        Tab myTab           = tab("My listings",    mine);
        Tab messagesTab     = tab("Messages",       new MessagesView());
        Tab offersTab       = tab("Offers",         new OffersView());
        Tab checkoutTab     = tab("Checkout",       new TransactionCheckoutView());
        Tab notifTab        = tab("Notifications",  new NotificationsView());

        tabs.getTabs().addAll(browseTab, sellTab, myTab, messagesTab, offersTab, checkoutTab, notifTab);

        // Refresh on tab switch
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && newTab.getContent() instanceof Refreshable r) r.refresh();
        });

        setCenter(tabs);
    }

    private Tab tab(String label, javafx.scene.Node content) {
        Tab t = new Tab(label, content);
        return t;
    }
}
