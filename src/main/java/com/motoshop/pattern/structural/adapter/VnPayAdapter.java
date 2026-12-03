package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;

/**
 * Adapter chuyen doi {@link VnPayMockClient} ve giao dien {@link PaymentGateway}.
 */
public class VnPayAdapter implements PaymentGateway {

    private final VnPayMockClient client;

    public VnPayAdapter() {
        this(new VnPayMockClient());
    }

    public VnPayAdapter(VnPayMockClient client) {
        this.client = client;
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        long orderRef = request.orderId() != null ? request.orderId() : 0L;
        long amountVnd = request.amount() != null ? request.amount().longValue() : 0L;
        VnPayMockClient.VnPayResponse response = client.createVnPayTxn(orderRef, amountVnd, request.description());
        return new PaymentResult(
                "00".equals(response.responseCode()),
                PaymentMethod.VNPAY,
                response.vnpTxnNo(),
                response.vnpOrderInfo()
        );
    }

    @Override
    public PaymentResult refund(String transactionRef) {
        VnPayMockClient.VnPayResponse response = client.refundVnPayTxn(transactionRef);
        return new PaymentResult(
                "00".equals(response.responseCode()),
                PaymentMethod.VNPAY,
                response.vnpTxnNo(),
                response.vnpOrderInfo()
        );
    }
}
