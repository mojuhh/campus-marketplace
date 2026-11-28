package com.campusmarketplace.bl.model;

public enum ListingStatus {
    DRAFT("Draft"),
    ACTIVE("Active"),
    RESERVED("Reserved"),
    SOLD("Sold"),
    REMOVED("Removed");

    private final String label;

    ListingStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
    @Override public String toString() { return label; }
}
