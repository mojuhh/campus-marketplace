package com.campusmarketplace.bl.model;

public enum Condition {
    NEW("New"),
    LIKE_NEW("Like New"),
    GOOD("Good"),
    FAIR("Fair");

    private final String label;

    Condition(String label) { this.label = label; }
    public String getLabel() { return label; }

    public static Condition fromLabel(String label) {
        for (Condition c : values()) {
            if (c.label.equalsIgnoreCase(label) || c.name().equalsIgnoreCase(label)) return c;
        }
        throw new IllegalArgumentException("Unknown condition: " + label);
    }

    @Override public String toString() { return label; }
}
