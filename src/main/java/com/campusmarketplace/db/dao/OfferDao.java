package com.campusmarketplace.db.dao;

import com.campusmarketplace.bl.model.Offer;
import com.campusmarketplace.bl.repository.OfferRepository;
import com.campusmarketplace.db.DataAccessException;
import com.campusmarketplace.db.DatabaseManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OfferDao implements OfferRepository {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override
    public synchronized Offer save(Offer offer) {
        if (offer == null) throw new DataAccessException("Cannot save null offer.");
        if (offer.getOfferId() <= 0) {
            offer.setOfferId(db.nextId());
        }
        db.getState().offers.put(offer.getOfferId(), offer);
        db.commit();
        return offer;
    }

    @Override
    public synchronized Optional<Offer> findById(int offerId) {
        return Optional.ofNullable(db.getState().offers.get(offerId));
    }

    @Override
    public synchronized List<Offer> findAll() {
        return new ArrayList<>(db.getState().offers.values());
    }

    @Override
    public synchronized List<Offer> findByListingId(int listingId) {
        return db.getState().offers.values().stream()
                .filter(o -> o.getListing() != null && o.getListing().getListingId() == listingId)
                .toList();
    }
}
