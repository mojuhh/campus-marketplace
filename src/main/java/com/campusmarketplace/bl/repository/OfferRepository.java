package com.campusmarketplace.bl.repository;

import com.campusmarketplace.bl.model.Offer;
import java.util.List;
import java.util.Optional;

public interface OfferRepository {
    Offer save(Offer offer);
    Optional<Offer> findById(int offerId);
    List<Offer> findAll();
    List<Offer> findByListingId(int listingId);
}
