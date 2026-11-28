package com.campusmarketplace.bl.repository;

import com.campusmarketplace.bl.model.Transaction;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    Transaction save(Transaction transaction);
    Optional<Transaction> findByListingId(int listingId);
    List<Transaction> findAll();
}
