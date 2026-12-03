package com.motoshop.dto;

import com.motoshop.model.enums.TestDriveStatus;
import java.time.LocalDateTime;

/**
 * Thong tin mot lich hen lai thu cho khach hang va trang quan tri.
 */
public record TestDriveDto(
        Long id,
        Long vehicleId,
        String vehicleName,
        String customerName,
        String customerEmail,
        String customerPhone,
        LocalDateTime scheduledAt,
        TestDriveStatus status,
        String statusLabel,
        boolean canCancel
) {
}
