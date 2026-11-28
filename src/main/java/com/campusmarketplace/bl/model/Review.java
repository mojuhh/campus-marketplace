package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Review implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int reviewId;
    private final Student author;
    private final int rating;
    private final String comment;
    private final LocalDateTime createdAt;

    public Review(int reviewId, Student author, int rating, String comment) {
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating must be 1 to 5 stars.");
        this.reviewId = reviewId;
        this.author = author;
        this.rating = rating;
        this.comment = comment == null ? "" : comment.trim();
        this.createdAt = LocalDateTime.now();
    }

    public int getReviewId() { return reviewId; }
    public Student getAuthor() { return author; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
