package com.campusmarketplace.bl.controller;

import com.campusmarketplace.bl.model.Listing;
import com.campusmarketplace.bl.model.Offer;
import com.campusmarketplace.bl.model.Student;
import com.campusmarketplace.bl.repository.ListingRepository;
import com.campusmarketplace.bl.repository.OfferRepository;
import java.util.List;

/**
 * GRASP Controller for UC6 (Make, Accept, and Reject Offers).
 */
public class OfferController {
    private final OfferRepository offerRepo;
    private final ListingRepository listingRepo;
    private final NotificationService notificationService;

    public OfferController(OfferRepository offerRepo, ListingRepository listingRepo,
                           NotificationService notificationService) {
        this.offerRepo = offerRepo;
        this.listingRepo = listingRepo;
        this.notificationService = notificationService;
    }

    public Offer makeOffer(Student buyer, Listing listing, int amount) {
        if (buyer == null) throw new IllegalStateException("You must be logged in as a student.");
        Offer offer = buyer.makeOffer(listing, amount);
        Offer saved = offerRepo.save(offer);
        notificationService.notifyUser(listing.getSeller(),
                buyer.getName() + " made an offer of Rs " + amount + " on " + listing.getTitle() + ".");
        return saved;
    }

    public Offer acceptOffer(Student seller, Offer offer) {
        if (seller == null || offer == null) throw new IllegalArgumentException("Seller and offer are required.");
        if (offer.getListing().getSeller().getUserId() != seller.getUserId()) {
            throw new IllegalStateException("Only the seller can respond to this offer.");
        }
        offer.accept();
        listingRepo.save(offer.getListing());
        Offer saved = offerRepo.save(offer);
        notificationService.notifyUser(offer.getBuyer(),
                "Your offer on '" + offer.getListing().getTitle() + "' was accepted. Listing is now Reserved.");
        notificationService.notifyUser(seller,
                "You accepted " + offer.getBuyer().getName() + "'s offer on " + offer.getListing().getTitle() + ". Listing is now Reserved.");
        return saved;
    }

    public Offer rejectOffer(Student seller, Offer offer) {
        if (seller == null || offer == null) throw new IllegalArgumentException("Seller and offer are required.");
        if (offer.getListing().getSeller().getUserId() != seller.getUserId()) {
            throw new IllegalStateException("Only the seller can respond to this offer.");
        }
        offer.reject();
        Offer saved = offerRepo.save(offer);
        notificationService.notifyUser(offer.getBuyer(),
                "Your offer on '" + offer.getListing().getTitle() + "' was rejected.");
        return saved;
    }

    public List<Offer> getAllOffersForUser(Student user) {
        if (user == null) return List.of();
        return offerRepo.findAll().stream()
                .filter(o -> o.getBuyer().getUserId() == user.getUserId()
                        || o.getListing().getSeller().getUserId() == user.getUserId())
                .toList();
    }
}
