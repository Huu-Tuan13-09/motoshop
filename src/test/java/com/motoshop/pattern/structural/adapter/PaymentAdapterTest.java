package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern Adapter ({@link PaymentGateway}, {@link PaymentGatewayRegistry} va cac Adapter).
 */
class PaymentAdapterTest {

    private final PaymentGatewayRegistry registry = new PaymentGatewayRegistry();

    @Test
    void eachGatewayAdapterPaysAndRefundsWithStandardResult() {
        for (PaymentMethod method : PaymentMethod.values()) {
            PaymentGateway gateway = registry.getGateway(method);
            PaymentRequest req = new PaymentRequest(101L, new BigDecimal("5000000"), "khach@motoshop.vn", "Đặt cọc xe");

            PaymentResult payResult = gateway.pay(req);
            assertTrue(payResult.success(), "Pay phai thanh cong voi " + method);
            assertEquals(method, payResult.gateway());
            assertNotNull(payResult.transactionRef());
            assertFalse(payResult.transactionRef().isBlank());

            PaymentResult refundResult = gateway.refund(payResult.transactionRef());
            assertTrue(refundResult.success(), "Refund phai thanh cong voi " + method);
            assertEquals(method, refundResult.gateway());
            assertNotNull(refundResult.transactionRef());
        }
    }

    @Test
    void invalidAmountFailsPaymentGracefully() {
        PaymentRequest zeroAmount = new PaymentRequest(1L, BigDecimal.ZERO, "a@b.vn", "Test");
        for (PaymentMethod method : PaymentMethod.values()) {
            PaymentResult result = registry.getGateway(method).pay(zeroAmount);
            assertFalse(result.success());
        }
    }

    @Test
    void unsupportedOrNullMethodThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> registry.getGateway((PaymentMethod) null));
        assertThrows(IllegalArgumentException.class, () -> registry.getGateway("CRYPTO"));
        assertThrows(IllegalArgumentException.class, () -> registry.getGateway(""));
    }
}
