package com.campusmarketplace.bl.controller;

import com.campusmarketplace.bl.model.Category;
import com.campusmarketplace.bl.model.Condition;
import com.campusmarketplace.bl.model.Listing;
import com.campusmarketplace.bl.model.ListingStatus;
import com.campusmarketplace.bl.model.MeetupLocation;
import com.campusmarketplace.bl.model.Student;
import com.campusmarketplace.bl.repository.ListingRepository;
import com.campusmarketplace.bl.repository.ReferenceDataRepository;
import java.io.File;
import java.util.List;
import java.util.Locale;

/**
 * GRASP Controller for UC3 (Create Listing), UC4 (Browse/Filter), and My Listings management.
 */
public class ListingController {
    private final ListingRepository listingRepo;
    private final ReferenceDataRepository refRepo;

    public ListingController(ListingRepository listingRepo, ReferenceDataRepository refRepo) {
        this.listingRepo = listingRepo;
        this.refRepo = refRepo;
    }

    public Listing createListing(Student seller, String title, Category category, Condition condition,
                                 int price, MeetupLocation location, String description, List<File> imageFiles) {
        if (seller == null) throw new IllegalStateException("You must be logged in as a student.");
        Listing listing = seller.postListing(title, category, description, condition, price);
        if (location != null) listing.setMeetupLocation(location);
        if (imageFiles != null) {
            for (File f : imageFiles) listing.addImage(f);
        }
        return listingRepo.save(listing);
    }

    public List<Listing> searchActiveListings(String keyword, String categoryName, String conditionLabel, Integer maxPrice) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        int limit = (maxPrice == null || maxPrice <= 0) ? Integer.MAX_VALUE : maxPrice;
        return listingRepo.findAll().stream()
                .filter(Listing::isActive)
                .filter(l -> kw.isEmpty()
                        || (l.getTitle() != null && l.getTitle().toLowerCase(Locale.ROOT).contains(kw))
                        || (l.getDescription() != null && l.getDescription().toLowerCase(Locale.ROOT).contains(kw)))
                .filter(l -> categoryName == null || categoryName.isBlank() || "All".equalsIgnoreCase(categoryName)
                        || (l.getCategory() != null && l.getCategory().getName().equalsIgnoreCase(categoryName)))
                .filter(l -> conditionLabel == null || conditionLabel.isBlank() || "All".equalsIgnoreCase(conditionLabel)
                        || (l.getCondition() != null && l.getCondition().getLabel().equalsIgnoreCase(conditionLabel)))
                .filter(l -> l.getPrice() <= limit)
                .toList();
    }

    public List<Listing> getListingsBySeller(Student seller) {
        if (seller == null) return List.of();
        return listingRepo.findBySellerId(seller.getUserId()).stream()
                .filter(l -> l.getStatus() != ListingStatus.REMOVED)
                .toList();
    }

    public List<Listing> getReservedListings() {
        return listingRepo.findAll().stream()
                .filter(l -> l.getStatus() == ListingStatus.RESERVED)
                .toList();
    }

    public Listing editListing(Listing listing, String newTitle, String newDescription, int newPrice) {
        listing.edit(newTitle, newDescription, newPrice);
        return listingRepo.save(listing);
    }

    public Listing removeListing(Listing listing) {
        listing.remove();
        return listingRepo.save(listing);
    }

    public Listing reactivateListing(Listing listing) {
        listing.reactivate();
        return listingRepo.save(listing);
    }

    public List<Category> getCategories() { return refRepo.findAllCategories(); }
    public List<MeetupLocation> getMeetupLocations() { return refRepo.findAllMeetupLocations(); }
}
