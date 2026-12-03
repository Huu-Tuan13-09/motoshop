package com.motoshop.pattern.structural.adapter;

import java.util.UUID;

/**
 * Adaptee mo phong SDK cua cong thanh toan VNPay (dung vnpTxnNo va responseCode "00").
 */
public class VnPayMockClient {

    public record VnPayResponse(String responseCode, String vnpTxnNo, String vnpOrderInfo) {
    }

    public VnPayResponse createVnPayTxn(long orderRef, long amountVnd, String orderInfo) {
        if (amountVnd <= 0) {
            return new VnPayResponse("99", null, "Số tiền không hợp lệ");
        }
        String txnNo = "VNP-" + orderRef + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return new VnPayResponse("00", txnNo, "Thanh toán VNPay thành công: " + orderInfo);
    }

    public VnPayResponse refundVnPayTxn(String vnpTxnNo) {
        if (vnpTxnNo == null || vnpTxnNo.isBlank()) {
            return new VnPayResponse("99", null, "Thiếu mã giao dịch VNPay");
        }
        return new VnPayResponse("00", "REF-" + vnpTxnNo, "Hoàn tiền VNPay thành công");
    }
}
