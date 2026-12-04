package com.motoshop.pattern.structural.facade;

import com.motoshop.dto.CheckoutRequest;
import com.motoshop.dto.OrderConfirmationDto;
import com.motoshop.exception.IdempotencyConflictException;
import com.motoshop.exception.OrderValidationException;
import com.motoshop.exception.PaymentFailedException;
import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;
import com.motoshop.pattern.behavioral.observer.OrderCreatedEvent;
import com.motoshop.pattern.structural.adapter.PaymentGateway;
import com.motoshop.pattern.structural.adapter.PaymentGatewayRegistry;
import com.motoshop.pattern.structural.adapter.PaymentResult;
import com.motoshop.repository.IdempotencyRecordRepository;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.VehicleVariantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Kiem thu pattern Facade ({@link CheckoutFacade}):
 * Idempotency-Key, atomic stock decrement, VNPay HMAC URL, rollback giao dich khi loi.
 */
@SpringBootTest(properties = {
        "motoshop.payment.vnpay.tmn-code=TESTTMN",
        "motoshop.payment.vnpay.hash-secret=testsecret1234567890"
})
@ActiveProfiles("dev")
@RecordApplicationEvents
class CheckoutFacadeTest {

    @Autowired
    private CheckoutFacade checkoutFacade;

    @Autowired
    private VehicleVariantRepository variantRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private IdempotencyRecordRepository idempotencyRecordRepository;

    @Autowired
    private ApplicationEvents applicationEvents;

    @MockitoSpyBean
    private PaymentGatewayRegistry paymentGatewayRegistry;

    @Test
    void placeOrderSuccessWithIdempotencySavesOrderDecrementsStockAndPublishesEvent() {
        VehicleVariant variant = variantRepository.findBySku("HND-WAV-RED").orElseThrow();
        int initialStock = variant.getStockQty();
        long initialOrderCount = orderRepository.count();
        String idemKey = "idem-" + UUID.randomUUID();

        CheckoutRequest req = new CheckoutRequest(
                "an.nguyen@motoshop.vn",
                List.of(new CheckoutRequest.CartItemLine(variant.getId(), 1)),
                "HA_NOI",
                List.of(),
                null,
                "TET2026",
                false,
                null,
                PaymentMethod.VNPAY,
                idemKey,
                "127.0.0.1"
        );

        OrderConfirmationDto confirmation = checkoutFacade.placeOrder(req);

        assertNotNull(confirmation.orderId());
        assertEquals(OrderStatus.PENDING, confirmation.status());
        assertEquals(PaymentStatus.PENDING, confirmation.paymentStatus());
        assertNotNull(confirmation.paymentUrl());
        assertTrue(confirmation.paymentUrl().contains("vnp_SecureHash="));
        assertEquals(initialOrderCount + 1, orderRepository.count());

        VehicleVariant updatedVariant = variantRepository.findById(variant.getId()).orElseThrow();
        assertEquals(initialStock - 1, updatedVariant.getStockQty());

        // Goi lai cung Idempotency-Key -> tra ket qua cu, khong tao don moi, khong tru kho lan 2
        OrderConfirmationDto replay = checkoutFacade.placeOrder(req);
        assertEquals(confirmation.orderId(), replay.orderId());
        assertEquals(initialOrderCount + 1, orderRepository.count());
        assertEquals(initialStock - 1, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());

        // Dung cung Idempotency-Key cho payload khac -> 409 IdempotencyConflictException
        CheckoutRequest conflictingReq = new CheckoutRequest(
                "an.nguyen@motoshop.vn",
                List.of(new CheckoutRequest.CartItemLine(variant.getId(), 2)),
                "TP_HCM",
                List.of(),
                null,
                null,
                true,
                null,
                PaymentMethod.CASH_AT_STORE,
                idemKey,
                "127.0.0.1"
        );
        assertThrows(IdempotencyConflictException.class, () -> checkoutFacade.placeOrder(conflictingReq));

        assertEquals(1, applicationEvents.stream(OrderCreatedEvent.class)
                .filter(e -> e.orderId().equals(confirmation.orderId()))
                .count());

        // Don dep
        idempotencyRecordRepository.findByIdempotencyKey(idemKey).ifPresent(idempotencyRecordRepository::delete);
        Order created = orderRepository.findById(confirmation.orderId()).orElseThrow();
        orderRepository.delete(created);
        updatedVariant.setStockQty(initialStock);
        variantRepository.save(updatedVariant);
    }

    @Test
    void placeOrderRollsBackWhenValidationFailsOrPaymentFails() {
        VehicleVariant variant = variantRepository.findBySku("HND-WAV-WHT").orElseThrow();
        int initialStock = variant.getStockQty();
        long initialOrderCount = orderRepository.count();

        CheckoutRequest invalidStockReq = new CheckoutRequest(
                "an.nguyen@motoshop.vn",
                List.of(new CheckoutRequest.CartItemLine(variant.getId(), 999)),
                "HA_NOI",
                List.of(),
                null,
                null,
                false,
                null,
                PaymentMethod.CASH_AT_STORE
        );
        assertThrows(OrderValidationException.class, () -> checkoutFacade.placeOrder(invalidStockReq));
        assertEquals(initialOrderCount, orderRepository.count());
        assertEquals(initialStock, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());

        PaymentGateway failingGateway = mock(PaymentGateway.class);
        when(failingGateway.pay(any())).thenReturn(
                new PaymentResult(false, PaymentMethod.MOMO, PaymentStatus.FAILED, null, null, null, "Lỗi từ cổng MoMo"));
        doReturn(failingGateway).when(paymentGatewayRegistry).getGateway(PaymentMethod.MOMO);

        CheckoutRequest paymentFailReq = new CheckoutRequest(
                "an.nguyen@motoshop.vn",
                List.of(new CheckoutRequest.CartItemLine(variant.getId(), 1)),
                "HA_NOI",
                List.of(),
                null,
                null,
                false,
                new BigDecimal("5000000"),
                PaymentMethod.MOMO
        );

        assertThrows(PaymentFailedException.class, () -> checkoutFacade.placeOrder(paymentFailReq));
        assertEquals(initialOrderCount, orderRepository.count());
        assertEquals(initialStock, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());
        assertEquals(0, applicationEvents.stream(OrderCreatedEvent.class).count());
    }
}
