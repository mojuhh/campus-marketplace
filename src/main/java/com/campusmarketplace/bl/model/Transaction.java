package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Transaction for a reserved listing.
 * GRASP Information Expert & Creator (creates Payment and Review).
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private int transactionId;
    private final Listing listing;
    private final Student buyer;
    private final int agreedPrice;
    private LocalDateTime meetupTime;
    private TransactionStatus status;
    private LocalDateTime completedAt;
    private final List<Payment> payments = new ArrayList<>();
    private final List<Review> reviews = new ArrayList<>();

    public Transaction(int transactionId, Listing listing, Student buyer, int agreedPrice, LocalDateTime meetupTime) {
        this.transactionId = transactionId;
        this.listing = listing;
        this.buyer = buyer;
        this.agreedPrice = agreedPrice;
        this.meetupTime = meetupTime != null ? meetupTime : LocalDateTime.now().plusDays(1);
        this.status = TransactionStatus.PENDING;
    }

    public Payment createPayment(PaymentMethod method, int amount) {
        if (method == null) throw new IllegalArgumentException("Payment method is required.");
        if (amount <= 0) throw new IllegalArgumentException("Payment amount must be positive.");
        Payment p = new Payment(payments.size() + 1, method, amount);
        payments.add(p);
        return p;
    }

    public void complete() {
        this.status = TransactionStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        if (listing != null) listing.markSold();
    }

    public boolean canBeReviewedBy(Student student) {
        if (student == null || status != TransactionStatus.COMPLETED) return false;
        if (getSeller() != null && getSeller().getUserId() == student.getUserId()) return false;
        return reviews.stream().noneMatch(r -> r.getAuthor() != null && r.getAuthor().getUserId() == student.getUserId());
    }

    public Review addReview(Student author, int stars, String comment) {
        if (!canBeReviewedBy(author)) {
            throw new IllegalStateException("Transaction must be completed and not already reviewed by this user.");
        }
        Review review = new Review(reviews.size() + 1, author, stars, comment);
        reviews.add(review);
        if (getSeller() != null) getSeller().addRating(stars);
        return review;
    }

    public Student getSeller() { return listing != null ? listing.getSeller() : null; }
    public Listing getListing() { return listing; }
    public Student getBuyer() { return buyer; }
    public int getAgreedPrice() { return agreedPrice; }
    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }
    public LocalDateTime getMeetupTime() { return meetupTime; }
    public void setMeetupTime(LocalDateTime meetupTime) { this.meetupTime = meetupTime; }
    public TransactionStatus getStatus() { return status; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public List<Payment> getPayments() { return Collections.unmodifiableList(payments); }
    public List<Review> getReviews() { return Collections.unmodifiableList(reviews); }
}
