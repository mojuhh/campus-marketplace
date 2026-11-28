package com.campusmarketplace.db.dao;

import com.campusmarketplace.bl.model.Listing;
import com.campusmarketplace.bl.repository.ListingRepository;
import com.campusmarketplace.db.DataAccessException;
import com.campusmarketplace.db.DatabaseManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ListingDao implements ListingRepository {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override
    public synchronized Listing save(Listing listing) {
        if (listing == null) throw new DataAccessException("Cannot save null listing.");
        if (listing.getListingId() <= 0) {
            listing.setListingId(db.nextId());
        }
        db.getState().listings.put(listing.getListingId(), listing);
        db.commit();
        return listing;
    }

    @Override
    public synchronized Optional<Listing> findById(int listingId) {
        return Optional.ofNullable(db.getState().listings.get(listingId));
    }

    @Override
    public synchronized List<Listing> findAll() {
        return new ArrayList<>(db.getState().listings.values());
    }

    @Override
    public synchronized List<Listing> findBySellerId(int sellerUserId) {
        return db.getState().listings.values().stream()
                .filter(l -> l.getSeller() != null && l.getSeller().getUserId() == sellerUserId)
                .toList();
    }
}
