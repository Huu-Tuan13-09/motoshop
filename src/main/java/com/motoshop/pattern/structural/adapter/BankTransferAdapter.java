package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;

/**
 * Adapter chuyen doi {@link BankTransferMockClient} ve giao dien {@link PaymentGateway}.
 */
public class BankTransferAdapter implements PaymentGateway {

    private final BankTransferMockClient client;

    public BankTransferAdapter() {
        this(new BankTransferMockClient());
    }

    public BankTransferAdapter(BankTransferMockClient client) {
        this.client = client;
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        String label = "ORDER-" + (request.orderId() != null ? request.orderId() : "0");
        double amount = request.amount() != null ? request.amount().doubleValue() : 0.0;
        BankTransferMockClient.BankSlip slip = client.recordTransfer(label, amount);
        return new PaymentResult(
                slip.confirmed(),
                PaymentMethod.BANK_TRANSFER,
                slip.bankRefCode(),
                slip.note()
        );
    }

    @Override
    public PaymentResult refund(String transactionRef) {
        BankTransferMockClient.BankSlip slip = client.reverseTransfer(transactionRef);
        return new PaymentResult(
                slip.confirmed(),
                PaymentMethod.BANK_TRANSFER,
                slip.bankRefCode(),
                slip.note()
        );
    }
}
