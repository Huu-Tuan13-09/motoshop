package com.motoshop.dto;

import com.motoshop.model.enums.NotificationChannel;
import java.time.LocalDateTime;

/**
 * Thong tin mot thong bao hien thi tren giao dien nguoi dung.
 */
public record NotificationDto(
        Long id,
        NotificationChannel channel,
        String title,
        String content,
        LocalDateTime sentAt,
        boolean read,
        String deliveryStatus
) {
    public NotificationDto(Long id, NotificationChannel channel, String title, String content, LocalDateTime sentAt) {
        this(id, channel, title, content, sentAt, false, "DELIVERED");
    }
}
