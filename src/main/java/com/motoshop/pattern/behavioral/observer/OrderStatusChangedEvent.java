package com.motoshop.pattern.behavioral.observer;

import com.motoshop.model.enums.OrderStatus;

/**
 * <h3>Design Pattern: Observer (Behavioral)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Khi đơn hàng được tạo hoặc đổi trạng thái, hệ thống cần thực hiện
 * nhiều tác vụ phụ độc lập (gửi thông báo khách qua Bridge, hoàn trả/kiểm tra tồn kho,
 * ghi nhật ký lịch sử trạng thái, cảnh báo admin khi tồn kho thấp). Nếu nhồi tất cả vào
 * {@code OrderService} sẽ gây gắn kết chặt và khó mở rộng.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code ApplicationEventPublisher}: Subject phát các sự kiện nghiệp vụ.</li>
 *   <li>{@link OrderCreatedEvent}, {@link OrderStatusChangedEvent}, {@link LowStockEvent}:
 *   Các đối tượng sự kiện mang dữ liệu ngữ cảnh.</li>
 *   <li>{@link NotificationListener}, {@link InventoryListener}, {@link AuditListener},
 *   {@link LowStockListener}: Các Observer lắng nghe độc lập; thêm listener mới không cần sửa code phát.</li>
 * </ul>
 */
public record OrderStatusChangedEvent(
        Long orderId,
        OrderStatus fromStatus,
        OrderStatus toStatus,
        String changedBy
) {
}
