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

    public PaymentGatewayRegistry() {
        gateways.put(PaymentMethod.VNPAY, new VnPayAdapter());
        gateways.put(PaymentMethod.MOMO, new MomoAdapter());
        gateways.put(PaymentMethod.BANK_TRANSFER, new BankTransferAdapter());
        gateways.put(PaymentMethod.CASH_AT_STORE, new CashAtStoreAdapter());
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
