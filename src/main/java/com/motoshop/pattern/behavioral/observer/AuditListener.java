package com.motoshop.pattern.behavioral.observer;

import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.OrderStatusHistory;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.OrderStatusHistoryRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Observer ghi nhat ky lich su chuyen trang thai don hang vao bang order_status_history.
 */
@Component
public class AuditListener {

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;

    public AuditListener(OrderRepository orderRepository,
                         OrderStatusHistoryRepository historyRepository) {
        this.orderRepository = orderRepository;
        this.historyRepository = historyRepository;
    }

    @EventListener
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        Order order = orderRepository.findById(event.orderId()).orElse(null);
        if (order == null) {
            return;
        }
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setFromStatus(event.fromStatus());
        history.setToStatus(event.toStatus());
        history.setChangedBy(event.changedBy());
        history.setChangedAt(LocalDateTime.now());
        order.getStatusHistories().add(history);
        historyRepository.save(history);
    }
}
