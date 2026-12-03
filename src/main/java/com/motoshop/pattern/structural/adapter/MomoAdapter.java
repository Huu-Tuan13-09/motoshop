package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;

/**
 * Adapter chuyen doi {@link MomoMockClient} ve giao dien {@link PaymentGateway}.
 */
public class MomoAdapter implements PaymentGateway {

    private final MomoMockClient client;

    public MomoAdapter() {
        this(new MomoMockClient());
    }

    public MomoAdapter(MomoMockClient client) {
        this.client = client;
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        String partnerOrderId = "ORD-" + (request.orderId() != null ? request.orderId() : "NEW");
        MomoMockClient.MomoReceipt receipt = client.sendMomoPayment(
                partnerOrderId, request.amount(), request.customerEmail());
        return new PaymentResult(
                receipt.resultCode() == 0,
                PaymentMethod.MOMO,
                receipt.transId(),
                receipt.statusText()
        );
    }

    @Override
    public PaymentResult refund(String transactionRef) {
        MomoMockClient.MomoReceipt receipt = client.cancelMomoPayment(transactionRef);
        return new PaymentResult(
                receipt.resultCode() == 0,
                PaymentMethod.MOMO,
                receipt.transId(),
                receipt.statusText()
        );
    }
}
