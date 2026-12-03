package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;

/**
 * Adapter chuyen doi {@link CashAtStoreMockClient} ve giao dien {@link PaymentGateway}.
 */
public class CashAtStoreAdapter implements PaymentGateway {

    private final CashAtStoreMockClient client;

    public CashAtStoreAdapter() {
        this(new CashAtStoreMockClient());
    }

    public CashAtStoreAdapter(CashAtStoreMockClient client) {
        this.client = client;
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        CashAtStoreMockClient.StoreReceipt receipt = client.createStoreReceipt(request.orderId(), request.amount());
        return new PaymentResult(
                receipt.accepted(),
                PaymentMethod.CASH_AT_STORE,
                receipt.receiptCode(),
                receipt.detail()
        );
    }

    @Override
    public PaymentResult refund(String transactionRef) {
        CashAtStoreMockClient.StoreReceipt receipt = client.voidStoreReceipt(transactionRef);
        return new PaymentResult(
                receipt.accepted(),
                PaymentMethod.CASH_AT_STORE,
                receipt.receiptCode(),
                receipt.detail()
        );
    }
}
