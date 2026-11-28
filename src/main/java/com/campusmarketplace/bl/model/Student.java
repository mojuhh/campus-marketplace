package com.campusmarketplace.bl.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Student user entity.
 * GRASP Creator for Listing, Conversation, Offer, Report, and VerificationToken.
 */
public class Student extends User {
    private static final long serialVersionUID = 1L;

    private String studentId;
    private double averageRating;
    private int ratingCount;

    public Student(int userId, String studentId, String name, String universityEmail,
                   String passwordHash, AccountStatus status) {
        super(userId, name, universityEmail, passwordHash, status);
        this.studentId = studentId;
    }

    public Listing postListing(String title, Category category, String description,
                               Condition condition, int price) {
        Listing listing = new Listing(0, this, title, description, condition, price, category);
        if (!listing.validate()) {
            throw new IllegalArgumentException("Listing title and positive price are required.");
        }
        listing.publish();
        return listing;
    }

    public Conversation startConversation(Listing listing) {
        if (listing == null) throw new IllegalArgumentException("Listing is required.");
        return new Conversation(0, listing, this);
    }

    public Offer makeOffer(Listing listing, int amount) {
        if (listing == null) throw new IllegalArgumentException("Listing is required.");
        Offer offer = new Offer(0, listing, this, amount);
        offer.validateAgainst(listing);
        return offer;
    }

    public Report fileReport(Listing targetListing, User targetUser, ReportReason reason, String details) {
        Report report = new Report(0, this, targetListing, targetUser, reason, details);
        if (!report.validate()) {
            throw new IllegalArgumentException("Report target and reason/details are required.");
        }
        return report;
    }

    public VerificationToken issueToken() {
        String code = String.format("%06d", Math.abs(UUID.randomUUID().hashCode()) % 1_000_000);
        return new VerificationToken(code, this.getUserId(), LocalDateTime.now(), LocalDateTime.now().plusHours(24));
    }

    public void addRating(int stars) {
        if (stars < 1 || stars > 5) throw new IllegalArgumentException("Rating must be between 1 and 5.");
        double total = averageRating * ratingCount + stars;
        ratingCount++;
        averageRating = total / ratingCount;
    }

    public double getAverageRating() { return averageRating; }
    public int getRatingCount() { return ratingCount; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    @Override
    public String getRole() { return "STUDENT"; }
}
