package com.motoshop.dto;

import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * Du lieu form dat lich lai thu xe cua khach hang.
 */
public class TestDriveForm {

    @NotNull(message = "Vui lòng chọn mẫu xe muốn lái thử.")
    private Long vehicleId;

    @NotNull(message = "Vui lòng chọn ngày giờ hẹn lái thử.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime scheduledAt;

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
}
