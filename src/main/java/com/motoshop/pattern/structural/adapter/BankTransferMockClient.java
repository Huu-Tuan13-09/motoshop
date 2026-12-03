package com.motoshop.pattern.structural.adapter;

import java.util.UUID;

/**
 * Adaptee mo phong he thong doi soat chuyen khoan ngan hang.
 */
public class BankTransferMockClient {

    public record BankSlip(boolean confirmed, String bankRefCode, String note) {
    }

    public BankSlip recordTransfer(String referenceLabel, double amountInVnd) {
        if (amountInVnd <= 0) {
            return new BankSlip(false, null, "Số tiền chuyển khoản không hợp lệ");
        }
        String ref = "BANK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new BankSlip(true, ref, "Đã ghi nhận chuyển khoản: " + referenceLabel);
    }

    public BankSlip reverseTransfer(String bankRefCode) {
        if (bankRefCode == null || bankRefCode.isBlank()) {
            return new BankSlip(false, null, "Thiếu mã tham chiếu ngân hàng");
        }
        return new BankSlip(true, "REV-" + bankRefCode, "Đã hoàn tiền chuyển khoản ngân hàng");
    }
}
