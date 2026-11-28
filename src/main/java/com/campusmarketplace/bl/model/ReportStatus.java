package com.campusmarketplace.bl.model;

public enum ReportStatus {
    OPEN("Open"),
    RESOLVED("Resolved"),
    DISMISSED("Dismissed");

    private final String label;

    ReportStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
    @Override public String toString() { return label; }
}
