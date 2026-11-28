package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Offer placed by a buyer on a listing.
 * GRASP Information Expert (validation/expiry) & Creator (creates Transaction).
 */
public class Offer implements Serializable {
    private static final long serialVersionUID = 1L;

    private int offerId;
    private final Listing listing;
    private final Student buyer;
    private final int amount;
    private OfferStatus status;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiresAt;

    public Offer(int offerId, Listing listing, Student buyer, int amount) {
        this.offerId = offerId;
        this.listing = listing;
        this.buyer = buyer;
        this.amount = amount;
        this.status = OfferStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = this.createdAt.plusDays(3);
    }

    public void validateAgainst(Listing target) {
        if (target == null || !target.isActive()) {
            throw new IllegalStateException("Offers can only be placed on active listings.");
        }
        if (buyer != null && target.getSeller() != null && buyer.getUserId() == target.getSeller().getUserId()) {
            throw new IllegalArgumentException("You cannot make an offer on your own listing.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Offer amount must be positive.");
        }
        if (amount < target.minimumOffer()) {
            throw new IllegalArgumentException("Offer must be at least Rs " + target.minimumOffer() + " (50% of asking price).");
        }
    }

    public boolean isPending() { return status == OfferStatus.PENDING && !isExpired(); }
    public boolean isExpired() { return LocalDateTime.now().isAfter(expiresAt); }

    public void accept() {
        if (!isPending()) throw new IllegalStateException("Offer is no longer pending.");
        this.status = OfferStatus.ACCEPTED;
        this.listing.markReserved();
    }

    public void reject() {
        if (!isPending()) throw new IllegalStateException("Offer is no longer pending.");
        this.status = OfferStatus.REJECTED;
    }

    public Transaction createTransaction(LocalDateTime time, MeetupLocation location) {
        if (this.status != OfferStatus.ACCEPTED) {
            throw new IllegalStateException("Only accepted offers can create a transaction.");
        }
        if (location != null) listing.setMeetupLocation(location);
        return new Transaction(0, listing, buyer, amount, time);
    }

    public int getOfferId() { return offerId; }
    public void setOfferId(int offerId) { this.offerId = offerId; }
    public Listing getListing() { return listing; }
    public Student getBuyer() { return buyer; }
    public int getAmount() { return amount; }
    public OfferStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
}
