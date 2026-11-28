package com.campusmarketplace.bl.model;

public enum PaymentMethod {
    CASH("Cash on meetup"),
    ONLINE("Online payment");

    private final String label;

    PaymentMethod(String label) { this.label = label; }
    public String getLabel() { return label; }
    @Override public String toString() { return label; }
}
