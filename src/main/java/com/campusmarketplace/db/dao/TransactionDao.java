package com.campusmarketplace.db.dao;

import com.campusmarketplace.bl.model.Transaction;
import com.campusmarketplace.bl.repository.TransactionRepository;
import com.campusmarketplace.db.DataAccessException;
import com.campusmarketplace.db.DatabaseManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionDao implements TransactionRepository {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override
    public synchronized Transaction save(Transaction transaction) {
        if (transaction == null) throw new DataAccessException("Cannot save null transaction.");
        if (transaction.getTransactionId() <= 0) {
            transaction.setTransactionId(db.nextId());
        }
        db.getState().transactions.put(transaction.getTransactionId(), transaction);
        db.commit();
        return transaction;
    }

    @Override
    public synchronized Optional<Transaction> findByListingId(int listingId) {
        return db.getState().transactions.values().stream()
                .filter(t -> t.getListing() != null && t.getListing().getListingId() == listingId)
                .findFirst();
    }

    @Override
    public synchronized List<Transaction> findAll() {
        return new ArrayList<>(db.getState().transactions.values());
    }
}
