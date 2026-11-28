package com.campusmarketplace.bl.model;

public enum ReportReason {
    MISLEADING_DESCRIPTION("Misleading description"),
    SPAM("Spam"),
    INAPPROPRIATE("Inappropriate content"),
    SCAM("Suspected scam"),
    OTHER("Other");

    private final String label;

    ReportReason(String label) { this.label = label; }
    public String getLabel() { return label; }

    public static ReportReason fromLabel(String label) {
        for (ReportReason r : values()) {
            if (r.label.equalsIgnoreCase(label) || r.name().equalsIgnoreCase(label)) return r;
        }
        return OTHER;
    }

    @Override public String toString() { return label; }
}
