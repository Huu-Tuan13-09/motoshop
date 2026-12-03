package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import java.util.Objects;

/**
 * <h3>Design Pattern: Bridge (Structural)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Hệ thống có nhiều loại thông báo nghiệp vụ (cập nhật đơn hàng,
 * nhắc lịch lái thử, cảnh báo tồn kho thấp) và nhiều kênh gửi độc lập (Email, SMS, In-App).
 * Nếu dùng kế thừa trực tiếp sẽ cần 3 × 3 = 9 lớp con, khó mở rộng khi thêm loại hoặc kênh mới.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code Notification}: Abstraction giữ tham chiếu tới {@link MessageChannel} và ủy quyền gửi.</li>
 *   <li>{@link OrderStatusNotification}, {@link TestDriveReminderNotification},
 *   {@link LowStockAlertNotification}: RefinedAbstraction định dạng nội dung từng loại thông báo.</li>
 *   <li>{@link MessageChannel}: Implementor định nghĩa hợp đồng gửi theo kênh.</li>
 *   <li>{@link EmailChannel}, {@link SmsChannel}, {@link InAppChannel}: ConcreteImplementor.</li>
 * </ul>
 */
public abstract class Notification {

    protected final MessageChannel channel;

    protected Notification(MessageChannel channel) {
        this.channel = Objects.requireNonNull(channel, "MessageChannel không được null");
    }

    public abstract void sendTo(User recipient);
}
