package com.campusmarketplace.bl.model;

public enum SuspensionType {
    NONE("None"),
    DAYS_7("Days7"),
    DAYS_30("Days30"),
    PERMANENT("Permanent");

    private final String label;

    SuspensionType(String label) { this.label = label; }
    public String getLabel() { return label; }

    public static SuspensionType fromLabel(String label) {
        for (SuspensionType s : values()) {
            if (s.label.equalsIgnoreCase(label) || s.name().equalsIgnoreCase(label)) return s;
        }
        throw new IllegalArgumentException("Unknown suspension type: " + label);
    }

    @Override public String toString() { return label; }
}
