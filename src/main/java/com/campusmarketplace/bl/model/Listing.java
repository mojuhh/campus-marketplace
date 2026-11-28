package com.campusmarketplace.bl.model;

import java.io.File;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Marketplace listing entity.
 * GRASP Information Expert (validation, status transitions, min offer) & Creator (ListingImage).
 */
public class Listing implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int MAX_IMAGES = 5;

    private int listingId;
    private Student seller;
    private String title;
    private String description;
    private Condition condition;
    private int price;
    private ListingStatus status;
    private Category category;
    private MeetupLocation meetupLocation;
    private final List<ListingImage> images = new ArrayList<>();
    private LocalDateTime postedAt;
    private LocalDateTime updatedAt;

    public Listing(int listingId, Student seller, String title, String description,
                   Condition condition, int price, Category category) {
        this.listingId = listingId;
        this.seller = seller;
        this.title = title;
        this.description = description;
        this.condition = condition;
        this.price = price;
        this.category = category;
        this.status = ListingStatus.DRAFT;
        this.postedAt = LocalDateTime.now();
        this.updatedAt = this.postedAt;
    }

    public ListingImage addImage(File file) {
        if (file == null) throw new IllegalArgumentException("File cannot be null.");
        if (images.size() >= MAX_IMAGES) {
            throw new IllegalStateException("You can attach at most " + MAX_IMAGES + " images.");
        }
        if (file.length() > ListingImage.MAX_SIZE_BYTES || file.length() <= 0) {
            throw new IllegalArgumentException(file.getName() + " exceeds the 5 MB limit or is invalid.");
        }
        byte[] bytes = null;
        try {
            if (file.exists() && file.isFile()) {
                bytes = java.nio.file.Files.readAllBytes(file.toPath());
            }
        } catch (java.io.IOException ignored) {}

        ListingImage img = new ListingImage(images.size() + 1, file.getName(), file.length(), bytes);
        if (!img.isValid()) {
            throw new IllegalArgumentException(file.getName() + " exceeds the 5 MB limit or is invalid.");
        }
        images.add(img);
        this.updatedAt = LocalDateTime.now();
        return img;
    }

    public boolean validate() {
        return title != null && !title.isBlank() && price > 0 && category != null && condition != null;
    }

    public void setMeetupLocation(MeetupLocation loc) {
        this.meetupLocation = loc;
        this.updatedAt = LocalDateTime.now();
    }

    public void publish() {
        if (!validate()) throw new IllegalStateException("Cannot publish an invalid listing.");
        this.status = ListingStatus.ACTIVE;
        this.postedAt = LocalDateTime.now();
        this.updatedAt = this.postedAt;
    }

    public boolean isActive() { return status == ListingStatus.ACTIVE; }
    public int minimumOffer() { return Math.max(1, (int) Math.ceil(price * 0.5)); }
    public boolean canEditPrice() { return status == ListingStatus.ACTIVE || status == ListingStatus.DRAFT; }

    public void edit(String newTitle, String newDescription, int newPrice) {
        if (newTitle != null && !newTitle.isBlank()) this.title = newTitle.trim();
        if (newDescription != null) this.description = newDescription.trim();
        if (newPrice > 0 && canEditPrice()) this.price = newPrice;
        this.updatedAt = LocalDateTime.now();
    }

    public void markReserved() { this.status = ListingStatus.RESERVED; this.updatedAt = LocalDateTime.now(); }
    public void markSold()     { this.status = ListingStatus.SOLD;     this.updatedAt = LocalDateTime.now(); }
    public void reactivate()   { this.status = ListingStatus.ACTIVE;   this.updatedAt = LocalDateTime.now(); }
    public void remove()       { this.status = ListingStatus.REMOVED;  this.updatedAt = LocalDateTime.now(); }
    public void clearImages()  { this.images.clear();                  this.updatedAt = LocalDateTime.now(); }

    public int getListingId() { return listingId; }
    public void setListingId(int listingId) { this.listingId = listingId; }
    public Student getSeller() { return seller; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Condition getCondition() { return condition; }
    public int getPrice() { return price; }
    public ListingStatus getStatus() { return status; }
    public Category getCategory() { return category; }
    public MeetupLocation getMeetupLocation() { return meetupLocation; }
    public List<ListingImage> getImages() { return Collections.unmodifiableList(images); }
    public LocalDateTime getPostedAt() { return postedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
