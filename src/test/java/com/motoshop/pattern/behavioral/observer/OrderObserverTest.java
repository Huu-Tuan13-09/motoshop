package com.motoshop.pattern.behavioral.observer;

import com.motoshop.model.enums.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.EventListener;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit/Integration test cho pattern Observer:
 * moi listener duoc goi dung 1 lan khi su kien phat ra va them listener moi khong sua code phat.
 */
@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class OrderObserverTest {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @MockitoSpyBean
    private NotificationListener notificationListener;

    @MockitoSpyBean
    private InventoryListener inventoryListener;

    @MockitoSpyBean
    private AuditListener auditListener;

    @MockitoSpyBean
    private LowStockListener lowStockListener;

    @Autowired
    private CustomTestObserver customTestObserver;

    @TestConfiguration
    static class ExtraObserverConfig {
        @Bean
        CustomTestObserver customTestObserver() {
            return new CustomTestObserver();
        }
    }

    static class CustomTestObserver {
        final AtomicInteger statusChangedHits = new AtomicInteger();

        @EventListener
        public void onStatusChanged(OrderStatusChangedEvent event) {
            statusChangedHits.incrementAndGet();
        }
    }

    @Test
    void publishingEventsInvokesEachObserverOnceAndSupportsNewListeners() {
        OrderCreatedEvent createdEvent = new OrderCreatedEvent(
                999999L, 1L, "khach@motoshop.vn", new BigDecimal("20000000"), new BigDecimal("2000000"));
        eventPublisher.publishEvent(createdEvent);

        verify(notificationListener, times(1)).onOrderCreated(createdEvent);
        verify(inventoryListener, times(1)).onOrderCreated(createdEvent);

        int beforeCustomHits = customTestObserver.statusChangedHits.get();
        OrderStatusChangedEvent statusEvent = new OrderStatusChangedEvent(
                999999L, OrderStatus.PENDING, OrderStatus.CONFIRMED, "staff@motoshop.vn");
        eventPublisher.publishEvent(statusEvent);

        verify(notificationListener, times(1)).onOrderStatusChanged(statusEvent);
        verify(inventoryListener, times(1)).onOrderStatusChanged(statusEvent);
        verify(auditListener, times(1)).onOrderStatusChanged(statusEvent);
        assertEquals(beforeCustomHits + 1, customTestObserver.statusChangedHits.get());

        LowStockEvent lowStockEvent = new LowStockEvent(1L, "Wave", "Đỏ", "WAV-RED", 2);
        eventPublisher.publishEvent(lowStockEvent);
        verify(lowStockListener, times(1)).onLowStock(lowStockEvent);
    }
}
