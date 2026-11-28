package com.campusmarketplace.bl.strategy;

import com.campusmarketplace.bl.model.Payment;
import java.util.UUID;

public class OnlinePaymentStrategy implements PaymentStrategy {
    private int attempts = 0;

    @Override
    public String process(Payment payment, String meetupLocationName) {
        attempts++;
        if (attempts % 2 == 1) {
            payment.markFailed();
            throw new IllegalStateException("Online payment gateway declined attempt #" + attempts + ". Please retry.");
        }
        String ref = "ONL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        payment.markPaid(ref);
        return "Online payment successful (Ref: " + ref + "). Meetup at " + meetupLocationName + ".";
    }
}
