package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int paymentId;
    private final PaymentMethod method;
    private final int amount;
    private PaymentStatus status;
    private String gatewayReference;
    private LocalDateTime paidAt;

    public Payment(int paymentId, PaymentMethod method, int amount) {
        this.paymentId = paymentId;
        this.method = method;
        this.amount = amount;
        this.status = PaymentStatus.PENDING;
    }

    public void markPaid(String reference) {
        this.status = PaymentStatus.PAID;
        this.gatewayReference = reference;
        this.paidAt = LocalDateTime.now();
    }

    public void markFailed() {
        this.status = PaymentStatus.FAILED;
    }

    public int getPaymentId() { return paymentId; }
    public PaymentMethod getMethod() { return method; }
    public int getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public String getGatewayReference() { return gatewayReference; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
