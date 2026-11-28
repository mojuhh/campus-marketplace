package com.campusmarketplace.bl.repository;

import com.campusmarketplace.bl.model.Listing;
import java.util.List;
import java.util.Optional;

public interface ListingRepository {
    Listing save(Listing listing);
    Optional<Listing> findById(int listingId);
    List<Listing> findAll();
    List<Listing> findBySellerId(int sellerUserId);
}
