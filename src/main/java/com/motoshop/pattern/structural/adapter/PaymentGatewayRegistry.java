package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * Dang ky va chon {@link PaymentGateway} Adapter tuong ung theo {@link PaymentMethod}.
 */
@Component
public class PaymentGatewayRegistry {

    private final Map<PaymentMethod, PaymentGateway> gateways = new EnumMap<>(PaymentMethod.class);

    public PaymentGatewayRegistry(VnPayAdapter vnPayAdapter,
                                  MomoAdapter momoAdapter,
                                  BankTransferAdapter bankTransferAdapter,
                                  CashAtStoreAdapter cashAtStoreAdapter) {
        gateways.put(PaymentMethod.VNPAY, vnPayAdapter);
        gateways.put(PaymentMethod.MOMO, momoAdapter);
        gateways.put(PaymentMethod.BANK_TRANSFER, bankTransferAdapter);
        gateways.put(PaymentMethod.CASH_AT_STORE, cashAtStoreAdapter);
    }

    public PaymentGateway getGateway(PaymentMethod method) {
        if (method == null || !gateways.containsKey(method)) {
            throw new IllegalArgumentException("Phương thức thanh toán không được hỗ trợ: " + method);
        }
        return gateways.get(method);
    }

    public PaymentGateway getGateway(String rawMethod) {
        if (rawMethod == null || rawMethod.isBlank()) {
            throw new IllegalArgumentException("Phương thức thanh toán không được để trống");
        }
        try {
            return getGateway(PaymentMethod.valueOf(rawMethod.trim().toUpperCase()));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Phương thức thanh toán không được hỗ trợ: " + rawMethod, ex);
        }
    }
}
