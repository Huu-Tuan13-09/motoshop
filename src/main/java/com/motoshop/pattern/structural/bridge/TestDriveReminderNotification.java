package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * RefinedAbstraction: Thong bao nhac lich hen lai thu xe cho khach hang.
 */
public class TestDriveReminderNotification extends Notification {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String vehicleName;
    private final LocalDateTime scheduledAt;

    public TestDriveReminderNotification(MessageChannel channel, String vehicleName, LocalDateTime scheduledAt) {
        super(channel);
        this.vehicleName = vehicleName;
        this.scheduledAt = scheduledAt;
    }

    @Override
    public void sendTo(User recipient) {
        String timeText = scheduledAt != null ? scheduledAt.format(FMT) : "sắp tới";
        String title = "Nhắc lịch lái thử: " + vehicleName;
        String content = "Quý khách có lịch lái thử mẫu xe " + vehicleName + " vào lúc " + timeText + " tại MotoShop.";
        channel.send(recipient, title, content);
    }
}
