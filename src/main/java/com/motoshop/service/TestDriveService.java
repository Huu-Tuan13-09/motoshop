package com.motoshop.service;

import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.TestDriveDto;
import com.motoshop.dto.TestDriveForm;
import com.motoshop.model.enums.TestDriveStatus;

import java.util.List;

/**
 * Nghiep vu dat lich va quan ly lich hen lai thu xe.
 */
public interface TestDriveService {

    List<VehicleOption> listActiveVehicleOptions();

    Long bookTestDrive(String customerEmail, TestDriveForm form);

    List<TestDriveDto> getBookingsForCustomer(String customerEmail);

    CursorPageDto<TestDriveDto> getBookingsForCustomerCursor(String customerEmail, Long cursor, int limit);

    void cancelByCustomer(Long bookingId, String customerEmail);

    List<TestDriveDto> listAllBookings();

    CursorPageDto<TestDriveDto> listAllBookingsCursor(Long cursor, int limit);

    void updateStatus(Long bookingId, TestDriveStatus newStatus);

    record VehicleOption(Long id, String name, String brandName) {
    }
}
