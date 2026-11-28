package com.campusmarketplace.db;

import com.campusmarketplace.bl.model.AdminAction;
import com.campusmarketplace.bl.model.Category;
import com.campusmarketplace.bl.model.Conversation;
import com.campusmarketplace.bl.model.Listing;
import com.campusmarketplace.bl.model.MeetupLocation;
import com.campusmarketplace.bl.model.Notification;
import com.campusmarketplace.bl.model.Offer;
import com.campusmarketplace.bl.model.Report;
import com.campusmarketplace.bl.model.Transaction;
import com.campusmarketplace.bl.model.User;
import com.campusmarketplace.bl.model.VerificationToken;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GoF Singleton managing database connectivity, schema metadata, and persistent storage.
 * Uses local file-backed persistence (data/campus_marketplace.db) when no external JDBC driver
 * is configured on the classpath, while exposing standard java.sql.Connection support.
 */
public final class DatabaseManager {
    private static volatile DatabaseManager instance;
    private static final Path DB_FILE = Paths.get("data", "campus_marketplace.db");

    private final String jdbcUrl;
    private DatabaseSnapshot state;
    private int nextSequence = 100;

    private DatabaseManager() {
        this.jdbcUrl = System.getProperty("campus.db.url", "");
        loadOrSeed();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) instance = new DatabaseManager();
            }
        }
        return instance;
    }

    public Connection openJdbcConnection() throws SQLException {
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new SQLException("No external JDBC URL configured; using embedded persistent store.");
        }
        return DriverManager.getConnection(jdbcUrl);
    }

    public synchronized int nextId() {
        return nextSequence++;
    }

    public synchronized DatabaseSnapshot getState() {
        return state;
    }

    public synchronized void commit() {
        try {
            if (DB_FILE.getParent() != null) {
                Files.createDirectories(DB_FILE.getParent());
            }
            state.nextSequence = this.nextSequence;
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(DB_FILE))) {
                out.writeObject(state);
            }
        } catch (IOException e) {
            throw new DataAccessException("Failed to persist database state to " + DB_FILE, e);
        }
    }

    private void loadOrSeed() {
        if (Files.exists(DB_FILE)) {
            try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(DB_FILE))) {
                Object obj = in.readObject();
                if (obj instanceof DatabaseSnapshot loaded) {
                    this.state = loaded;
                    this.nextSequence = Math.max(100, loaded.nextSequence);
                    return;
                }
            } catch (IOException | ClassNotFoundException ignored) {
                // Re-seed if schema version changed
            }
        }
        this.state = new DatabaseSnapshot();
        seedInitialData();
        commit();
    }

    private void seedInitialData() {
        String[] catNames = {"Books", "Electronics", "Furniture", "Clothing", "Stationery", "Sports", "Other"};
        for (int i = 0; i < catNames.length; i++) {
            state.categories.add(new Category(i + 1, catNames[i]));
        }

        state.locations.add(new MeetupLocation(1, "Main Library Entrance", "Ground floor lobby"));
        state.locations.add(new MeetupLocation(2, "Cafeteria", "Main student cafe"));
        state.locations.add(new MeetupLocation(3, "Admin Block Lobby", "Reception area"));
        state.locations.add(new MeetupLocation(4, "Sports Complex Gate", "Main entrance"));
    }

    public static final class DatabaseSnapshot implements Serializable {
        private static final long serialVersionUID = 1L;
        public int nextSequence = 100;
        public final Map<Integer, User> users = new LinkedHashMap<>();
        public final Map<String, VerificationToken> tokens = new LinkedHashMap<>();
        public final List<Category> categories = new ArrayList<>();
        public final List<MeetupLocation> locations = new ArrayList<>();
        public final Map<Integer, Listing> listings = new LinkedHashMap<>();
        public final Map<Integer, Offer> offers = new LinkedHashMap<>();
        public final Map<Integer, Transaction> transactions = new LinkedHashMap<>();
        public final Map<Integer, Conversation> conversations = new LinkedHashMap<>();
        public final Map<Integer, Report> reports = new LinkedHashMap<>();
        public final List<AdminAction> adminActions = new ArrayList<>();
        public final List<Notification> notifications = new ArrayList<>();
    }
}
