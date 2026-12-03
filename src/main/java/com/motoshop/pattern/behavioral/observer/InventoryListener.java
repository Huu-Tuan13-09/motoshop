package com.motoshop.pattern.behavioral.observer;

import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.OrderItem;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.VehicleVariantRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer cap nhat/hoan tra ton kho khi doi trang thai don va phat {@link LowStockEvent}
 * khi ton kho giam xuong duoi nguong canh bao.
 */
@Component
public class InventoryListener {

    public static final int LOW_STOCK_THRESHOLD = 3;

    private final OrderRepository orderRepository;
    private final VehicleVariantRepository variantRepository;
    private final CachedVehicleCatalogProxy catalogProxy;
    private final ApplicationEventPublisher eventPublisher;

    public InventoryListener(OrderRepository orderRepository,
                             VehicleVariantRepository variantRepository,
                             CachedVehicleCatalogProxy catalogProxy,
                             ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.variantRepository = variantRepository;
        this.catalogProxy = catalogProxy;
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void onOrderCreated(OrderCreatedEvent event) {
        orderRepository.findById(event.orderId()).ifPresent(order -> {
            for (OrderItem item : order.getItems()) {
                VehicleVariant variant = item.getVariant();
                int qty = variant.getStockQty() != null ? variant.getStockQty() : 0;
                if (qty <= LOW_STOCK_THRESHOLD) {
                    eventPublisher.publishEvent(new LowStockEvent(
                            variant.getId(),
                            variant.getVehicle().getName(),
                            variant.getColorName(),
                            variant.getSku(),
                            qty
                    ));
                }
            }
        });
    }

    @EventListener
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        if (event.toStatus() == OrderStatus.CANCELLED && event.fromStatus() != OrderStatus.CANCELLED) {
            Order order = orderRepository.findById(event.orderId()).orElse(null);
            if (order != null) {
                for (OrderItem item : order.getItems()) {
                    VehicleVariant variant = item.getVariant();
                    int current = variant.getStockQty() != null ? variant.getStockQty() : 0;
                    variant.setStockQty(current + item.getQuantity());
                    variantRepository.save(variant);
                }
                catalogProxy.evictAll();
            }
        }
    }
}
