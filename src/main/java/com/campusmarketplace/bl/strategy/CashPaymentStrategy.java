package com.campusmarketplace.bl.strategy;

import com.campusmarketplace.bl.model.Payment;

public class CashPaymentStrategy implements PaymentStrategy {
    @Override
    public String process(Payment payment, String meetupLocationName) {
        return "Meetup scheduled at " + meetupLocationName + ". Pay cash (Rs " + payment.getAmount() + ") on arrival.";
    }
}
