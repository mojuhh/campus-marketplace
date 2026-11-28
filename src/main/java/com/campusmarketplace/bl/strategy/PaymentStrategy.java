package com.campusmarketplace.bl.strategy;

import com.campusmarketplace.bl.model.Payment;

/**
 * GoF Strategy + GRASP Protected Variation for payment processing.
 */
public interface PaymentStrategy {
    /**
     * Processes a payment and returns a user-facing status summary.
     * Throws IllegalStateException if the payment attempt fails.
     */
    String process(Payment payment, String meetupLocationName);
}
