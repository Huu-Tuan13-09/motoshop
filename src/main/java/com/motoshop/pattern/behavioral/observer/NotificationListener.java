package com.motoshop.pattern.behavioral.observer;

import com.motoshop.model.entity.Order;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.pattern.structural.bridge.EmailChannel;
import com.motoshop.pattern.structural.bridge.InAppChannel;
import com.motoshop.pattern.structural.bridge.OrderStatusNotification;
import com.motoshop.repository.OrderRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer lang nghe su kien tao don va doi trang thai de gui thong bao cho khach qua Bridge.
 */
@Component
public class NotificationListener {

    private final OrderRepository orderRepository;
    private final InAppChannel inAppChannel;
    private final EmailChannel emailChannel;

    public NotificationListener(OrderRepository orderRepository,
                                InAppChannel inAppChannel,
                                EmailChannel emailChannel) {
        this.orderRepository = orderRepository;
        this.inAppChannel = inAppChannel;
        this.emailChannel = emailChannel;
    }

    @EventListener
    public void onOrderCreated(OrderCreatedEvent event) {
        orderRepository.findById(event.orderId()).ifPresent(order ->
                notifyCustomer(order, OrderStatus.PENDING));
    }

    @EventListener
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        orderRepository.findById(event.orderId()).ifPresent(order ->
                notifyCustomer(order, event.toStatus()));
    }

    private void notifyCustomer(Order order, OrderStatus status) {
        new OrderStatusNotification(inAppChannel, order.getId(), status).sendTo(order.getUser());
        new OrderStatusNotification(emailChannel, order.getId(), status).sendTo(order.getUser());
    }
}
