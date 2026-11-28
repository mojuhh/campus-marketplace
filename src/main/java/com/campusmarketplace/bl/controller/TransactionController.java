package com.campusmarketplace.bl.controller;

import com.campusmarketplace.bl.model.Listing;
import com.campusmarketplace.bl.model.ListingStatus;
import com.campusmarketplace.bl.model.MeetupLocation;
import com.campusmarketplace.bl.model.Offer;
import com.campusmarketplace.bl.model.OfferStatus;
import com.campusmarketplace.bl.model.Payment;
import com.campusmarketplace.bl.model.PaymentMethod;
import com.campusmarketplace.bl.model.Review;
import com.campusmarketplace.bl.model.Student;
import com.campusmarketplace.bl.model.Transaction;
import com.campusmarketplace.bl.repository.ListingRepository;
import com.campusmarketplace.bl.repository.OfferRepository;
import com.campusmarketplace.bl.repository.TransactionRepository;
import com.campusmarketplace.bl.repository.UserRepository;
import com.campusmarketplace.bl.strategy.PaymentStrategy;
import com.campusmarketplace.bl.strategy.PaymentStrategyFactory;
import java.time.LocalDateTime;
import java.util.List;

/**
 * GRASP Controller for UC7 (Meetup scheduling, Strategy-based Payment, Confirmation, and Seller Rating).
 */
public class TransactionController {
    private final TransactionRepository txRepo;
    private final ListingRepository listingRepo;
    private final OfferRepository offerRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;
    private final PaymentStrategyFactory paymentFactory = new PaymentStrategyFactory();

    public TransactionController(TransactionRepository txRepo, ListingRepository listingRepo,
                                 OfferRepository offerRepo, UserRepository userRepo,
                                 NotificationService notificationService) {
        this.txRepo = txRepo;
        this.listingRepo = listingRepo;
        this.offerRepo = offerRepo;
        this.userRepo = userRepo;
        this.notificationService = notificationService;
    }

    public String scheduleAndPay(Student buyer, Listing listing, MeetupLocation location, PaymentMethod method) {
        if (buyer == null) throw new IllegalStateException("You must be logged in as a student.");
        if (listing == null) throw new IllegalArgumentException("No reserved listing selected.");
        if (listing.getStatus() != ListingStatus.RESERVED) {
            throw new IllegalStateException("Only reserved listings can be checked out.");
        }
        if (listing.getSeller() != null && listing.getSeller().getUserId() == buyer.getUserId()) {
            throw new IllegalStateException("You cannot purchase your own listing.");
        }
        Transaction tx = txRepo.findByListingId(listing.getListingId()).orElseGet(() -> {
            Offer accepted = offerRepo.findByListingId(listing.getListingId()).stream()
                    .filter(o -> o.getStatus() == OfferStatus.ACCEPTED)
                    .findFirst()
                    .orElse(null);
            if (accepted != null) {
                return accepted.createTransaction(LocalDateTime.now().plusDays(1), location);
            }
            if (location != null) listing.setMeetupLocation(location);
            return new Transaction(0, listing, buyer, listing.getPrice(), LocalDateTime.now().plusDays(1));
        });

        Payment payment = tx.createPayment(method, tx.getAgreedPrice());
        PaymentStrategy strategy = paymentFactory.getStrategy(method);
        try {
            String result = strategy.process(payment, location != null ? location.getName() : "Campus");
            txRepo.save(tx);
            listingRepo.save(listing);
            return result;
        } catch (RuntimeException ex) {
            txRepo.save(tx);
            throw ex;
        }
    }

    public Transaction confirmPaymentReceived(Student currentUser, Listing listing) {
        if (currentUser == null) throw new IllegalStateException("You must be logged in as a student.");
        if (listing == null) throw new IllegalArgumentException("No reserved listing selected.");
        if (listing.getStatus() != ListingStatus.RESERVED) {
            throw new IllegalStateException("Only reserved listings can be confirmed as sold.");
        }
        if (listing.getSeller() != null && listing.getSeller().getUserId() != currentUser.getUserId()) {
            throw new IllegalStateException("Only the seller can confirm payment received.");
        }
        Transaction tx = txRepo.findByListingId(listing.getListingId())
                .orElseGet(() -> {
                    Offer accepted = offerRepo.findByListingId(listing.getListingId()).stream()
                            .filter(o -> o.getStatus() == OfferStatus.ACCEPTED)
                            .findFirst()
                            .orElse(null);
                    if (accepted != null) {
                        return accepted.createTransaction(LocalDateTime.now(), listing.getMeetupLocation());
                    }
                    return new Transaction(0, listing, currentUser, listing.getPrice(), LocalDateTime.now());
                });
        tx.complete();
        listingRepo.save(listing);
        Transaction saved = txRepo.save(tx);
        notificationService.notifyUser(listing.getSeller(),
                "Payment confirmed. '" + listing.getTitle() + "' is now Sold.");
        if (tx.getBuyer() != null && tx.getBuyer().getUserId() != listing.getSeller().getUserId()) {
            notificationService.notifyUser(tx.getBuyer(),
                    "Your purchase of '" + listing.getTitle() + "' is complete!");
        }
        return saved;
    }

    public List<Transaction> getCompletedPurchasesToRate(Student buyer) {
        if (buyer == null) return List.of();
        return txRepo.findAll().stream()
                .filter(tx -> tx.getBuyer() != null && tx.getBuyer().getUserId() == buyer.getUserId())
                .filter(tx -> tx.canBeReviewedBy(buyer))
                .toList();
    }

    public Review rateSeller(Student reviewer, Transaction tx, int stars, String comment) {
        if (reviewer == null || tx == null) throw new IllegalArgumentException("Reviewer and transaction are required.");
        Review review = tx.addReview(reviewer, stars, comment);
        txRepo.save(tx);
        if (tx.getSeller() != null) userRepo.save(tx.getSeller());
        return review;
    }
}
