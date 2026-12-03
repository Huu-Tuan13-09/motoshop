package com.motoshop.pattern.structural.facade;

import com.motoshop.dto.CheckoutRequest;
import com.motoshop.dto.OrderConfirmationDto;
import com.motoshop.exception.OrderValidationException;
import com.motoshop.exception.PaymentFailedException;
import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.pattern.behavioral.observer.OrderCreatedEvent;
import com.motoshop.pattern.structural.adapter.PaymentGateway;
import com.motoshop.pattern.structural.adapter.PaymentGatewayRegistry;
import com.motoshop.pattern.structural.adapter.PaymentResult;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Kiem thu pattern Facade ({@link CheckoutFacade}):
 * luong thanh cong (7 buoc) va rollback giao dich khi loi thanh toan/kiem tra.
 */
@SpringBootTest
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
    private ApplicationEvents applicationEvents;

    @MockitoSpyBean
    private PaymentGatewayRegistry paymentGatewayRegistry;

    @Test
    void placeOrderSuccessSavesOrderDecrementsStockAndPublishesEvent() {
        VehicleVariant variant = variantRepository.findBySku("HND-WAV-RED").orElseThrow();
        int initialStock = variant.getStockQty();
        long initialOrderCount = orderRepository.count();

        CheckoutRequest req = new CheckoutRequest(
                "an.nguyen@motoshop.vn",
                List.of(new CheckoutRequest.CartItemLine(variant.getId(), 1)),
                "HA_NOI",
                List.of(),
                null,
                "TET2026",
                false,
                null,
                PaymentMethod.VNPAY
        );

        OrderConfirmationDto confirmation = checkoutFacade.placeOrder(req);

        assertNotNull(confirmation.orderId());
        assertEquals(OrderStatus.PENDING, confirmation.status());
        assertNotNull(confirmation.transactionRef());
        assertEquals(initialOrderCount + 1, orderRepository.count());

        VehicleVariant updatedVariant = variantRepository.findById(variant.getId()).orElseThrow();
        assertEquals(initialStock - 1, updatedVariant.getStockQty());

        assertEquals(1, applicationEvents.stream(OrderCreatedEvent.class)
                .filter(e -> e.orderId().equals(confirmation.orderId()))
                .count());

        // Don dep du lieu test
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

        // 1. Loi Chain (vuot ton kho)
        CheckoutRequest invalidStockReq = new CheckoutRequest(
                "an.nguyen@motoshop.vn",
                List.of(new CheckoutRequest.CartItemLine(variant.getId(), 999)),
                "HA_NOI",
                List.of(),
                null,
                null,
                false,
                null,
                PaymentMethod.MOMO
        );
        assertThrows(OrderValidationException.class, () -> checkoutFacade.placeOrder(invalidStockReq));
        assertEquals(initialOrderCount, orderRepository.count());
        assertEquals(initialStock, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());
        assertEquals(0, applicationEvents.stream(OrderCreatedEvent.class).count());

        // 2. Loi cong thanh toan -> rollback @Transactional va khong phat su kien
        PaymentGateway failingGateway = mock(PaymentGateway.class);
        when(failingGateway.pay(any())).thenReturn(
                new PaymentResult(false, PaymentMethod.MOMO, null, "Lỗi giả lập từ cổng MoMo"));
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
