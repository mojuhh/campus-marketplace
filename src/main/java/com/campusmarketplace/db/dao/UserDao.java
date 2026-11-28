package com.campusmarketplace.db.dao;

import com.campusmarketplace.bl.model.User;
import com.campusmarketplace.bl.model.VerificationToken;
import com.campusmarketplace.bl.repository.UserRepository;
import com.campusmarketplace.db.DataAccessException;
import com.campusmarketplace.db.DatabaseManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class UserDao implements UserRepository {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override
    public synchronized User save(User user) {
        if (user == null) throw new DataAccessException("Cannot save null user.");
        if (user.getUserId() <= 0) {
            user.setUserId(db.nextId());
        }
        db.getState().users.put(user.getUserId(), user);
        db.commit();
        return user;
    }

    @Override
    public synchronized Optional<User> findById(int userId) {
        return Optional.ofNullable(db.getState().users.get(userId));
    }

    @Override
    public synchronized Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        String target = email.trim().toLowerCase(Locale.ROOT);
        return db.getState().users.values().stream()
                .filter(u -> u.getUniversityEmail().equalsIgnoreCase(target))
                .findFirst();
    }

    @Override
    public synchronized List<User> findAll() {
        return new ArrayList<>(db.getState().users.values());
    }

    @Override
    public synchronized void delete(int userId) {
        db.getState().users.remove(userId);
        db.commit();
    }

    @Override
    public synchronized void saveToken(VerificationToken token) {
        if (token == null) throw new DataAccessException("Cannot save null token.");
        db.getState().tokens.put(token.getToken(), token);
        db.commit();
    }

    @Override
    public synchronized Optional<VerificationToken> findToken(String token) {
        if (token == null) return Optional.empty();
        return Optional.ofNullable(db.getState().tokens.get(token.trim()));
    }
}
