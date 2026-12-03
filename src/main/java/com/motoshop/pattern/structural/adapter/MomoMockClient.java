package com.motoshop.pattern.structural.adapter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Adaptee mo phong SDK cua vi dien tu MoMo (dung resultCode 0 va transId).
 */
public class MomoMockClient {

    public record MomoReceipt(int resultCode, String transId, String statusText) {
    }

    public MomoReceipt sendMomoPayment(String partnerOrderId, BigDecimal money, String payerEmail) {
        if (money == null || money.compareTo(BigDecimal.ZERO) <= 0) {
            return new MomoReceipt(1001, null, "Giao dịch MoMo thất bại do số tiền <= 0");
        }
        String transId = "MOMO-" + partnerOrderId + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return new MomoReceipt(0, transId, "Thanh toán ví MoMo thành công (" + payerEmail + ")");
    }

    public MomoReceipt cancelMomoPayment(String transId) {
        if (transId == null || transId.isBlank()) {
            return new MomoReceipt(1002, null, "Không tìm thấy mã giao dịch MoMo");
        }
        return new MomoReceipt(0, "REF-" + transId, "Đã hoàn tiền về ví MoMo");
    }
}
