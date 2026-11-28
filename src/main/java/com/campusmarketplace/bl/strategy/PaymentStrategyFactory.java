package com.campusmarketplace.bl.strategy;

import com.campusmarketplace.bl.model.PaymentMethod;

/**
 * GoF Factory Method for creating PaymentStrategy instances.
 */
public final class PaymentStrategyFactory {
    private final OnlinePaymentStrategy onlineStrategy = new OnlinePaymentStrategy();
    private final CashPaymentStrategy cashStrategy = new CashPaymentStrategy();

    public PaymentStrategy getStrategy(PaymentMethod method) {
        if (method == null) throw new IllegalArgumentException("Payment method is required.");
        return switch (method) {
            case CASH -> cashStrategy;
            case ONLINE -> onlineStrategy;
        };
    }
}
