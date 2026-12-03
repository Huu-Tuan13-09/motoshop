package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.OrderStatus;

/**
 * RefinedAbstraction: Thong bao cap nhat trang thai don hang cho khach.
 */
public class OrderStatusNotification extends Notification {

    private final Long orderId;
    private final OrderStatus newStatus;

    public OrderStatusNotification(MessageChannel channel, Long orderId, OrderStatus newStatus) {
        super(channel);
        this.orderId = orderId;
        this.newStatus = newStatus;
    }

    @Override
    public void sendTo(User recipient) {
        String statusText = newStatus != null ? newStatus.getDisplayName() : "Cập nhật";
        String title = "Cập nhật đơn hàng #" + orderId;
        String content = "Đơn hàng #" + orderId + " của quý khách hiện đang ở trạng thái: " + statusText + ".";
        channel.send(recipient, title, content);
    }
}
