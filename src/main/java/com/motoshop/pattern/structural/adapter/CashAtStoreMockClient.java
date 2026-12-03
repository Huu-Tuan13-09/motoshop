package com.motoshop.pattern.structural.adapter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Adaptee mo phong phieu thu tien mat / thanh toan truc tiep tai cua hang.
 */
public class CashAtStoreMockClient {

    public record StoreReceipt(boolean accepted, String receiptCode, String detail) {
    }

    public StoreReceipt createStoreReceipt(Long orderId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return new StoreReceipt(false, null, "Số tiền thu tại cửa hàng không hợp lệ");
        }
        String code = "CASH-" + (orderId != null ? orderId : "0") + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return new StoreReceipt(true, code, "Đã tạo phiếu hẹn thanh toán tại cửa hàng");
    }

    public StoreReceipt voidStoreReceipt(String receiptCode) {
        if (receiptCode == null || receiptCode.isBlank()) {
            return new StoreReceipt(false, null, "Thiếu mã phiếu thu");
        }
        return new StoreReceipt(true, "VOID-" + receiptCode, "Đã hủy phiếu thu tại cửa hàng");
    }
}
