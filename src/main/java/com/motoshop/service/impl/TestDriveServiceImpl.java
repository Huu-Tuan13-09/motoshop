package com.motoshop.service.impl;

import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.TestDriveDto;
import com.motoshop.dto.TestDriveForm;
import org.springframework.data.domain.PageRequest;
import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.TestDrive;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.enums.TestDriveStatus;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.structural.bridge.EmailChannel;
import com.motoshop.pattern.structural.bridge.InAppChannel;
import com.motoshop.pattern.structural.bridge.TestDriveReminderNotification;
import com.motoshop.repository.TestDriveRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.service.TestDriveService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Cai dat nghiep vu dat lich lai thu cho khach va xu ly xac nhan/hoan thanh cho Staff/Admin.
 */
@Service
public class TestDriveServiceImpl implements TestDriveService {

    private final TestDriveRepository testDriveRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final InAppChannel inAppChannel;
    private final EmailChannel emailChannel;

    public TestDriveServiceImpl(TestDriveRepository testDriveRepository,
                                VehicleRepository vehicleRepository,
                                UserRepository userRepository,
                                InAppChannel inAppChannel,
                                EmailChannel emailChannel) {
        this.testDriveRepository = testDriveRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.inAppChannel = inAppChannel;
        this.emailChannel = emailChannel;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleOption> listActiveVehicleOptions() {
        return vehicleRepository.findByStatus(VehicleStatus.ACTIVE)
                .stream()
                .map(v -> new VehicleOption(v.getId(), v.getName(), v.getBrand().getName()))
                .toList();
    }

    @Override
    @Transactional
    public Long bookTestDrive(String customerEmail, TestDriveForm form) {
        if (form.getScheduledAt() == null || !form.getScheduledAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Thời gian hẹn lái thử phải ở tương lai.");
        }
        User customer = userRepository.findByEmail(customerEmail.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản khách hàng."));
        Vehicle vehicle = vehicleRepository.findById(form.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mẫu xe #" + form.getVehicleId()));
        if (vehicle.getStatus() != VehicleStatus.ACTIVE) {
            throw new IllegalArgumentException("Mẫu xe này hiện không hỗ trợ đăng ký lái thử.");
        }

        TestDrive booking = new TestDrive();
        booking.setUser(customer);
        booking.setVehicle(vehicle);
        booking.setScheduledAt(form.getScheduledAt());
        booking.setStatus(TestDriveStatus.PENDING);
        return testDriveRepository.save(booking).getId();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TestDriveDto> getBookingsForCustomer(String customerEmail) {
        User customer = userRepository.findByEmail(customerEmail.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản khách hàng."));
        return testDriveRepository.findByUserIdOrderByScheduledAtDesc(customer.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageDto<TestDriveDto> getBookingsForCustomerCursor(String customerEmail, Long cursor, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        User customer = userRepository.findByEmail(customerEmail.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản khách hàng."));
        List<TestDriveDto> fetched = testDriveRepository
                .findCursorByUserId(customer.getId(), cursor, PageRequest.of(0, safeLimit + 1))
                .stream()
                .map(this::toDto)
                .toList();
        return CursorPageDto.of(fetched, safeLimit, TestDriveDto::id);
    }

    @Override
    @Transactional
    public void cancelByCustomer(Long bookingId, String customerEmail) {
        TestDrive booking = testDriveRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + bookingId));
        if (!booking.getUser().getEmail().equalsIgnoreCase(customerEmail)) {
            throw new AccessDeniedException("Bạn không có quyền hủy lịch hẹn này.");
        }
        if (booking.getStatus() == TestDriveStatus.COMPLETED || booking.getStatus() == TestDriveStatus.CANCELLED) {
            throw new IllegalStateTransitionException("Không thể hủy lịch hẹn đã hoàn thành hoặc đã hủy.");
        }
        booking.setStatus(TestDriveStatus.CANCELLED);
        testDriveRepository.save(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TestDriveDto> listAllBookings() {
        return testDriveRepository.findAllByOrderByScheduledAtDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageDto<TestDriveDto> listAllBookingsCursor(Long cursor, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<TestDriveDto> fetched = testDriveRepository
                .findAllCursor(cursor, PageRequest.of(0, safeLimit + 1))
                .stream()
                .map(this::toDto)
                .toList();
        return CursorPageDto.of(fetched, safeLimit, TestDriveDto::id);
    }

    @Override
    @Transactional
    public void updateStatus(Long bookingId, TestDriveStatus newStatus) {
        TestDrive booking = testDriveRepository.findWithDetailsById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + bookingId));
        if (booking.getStatus() == TestDriveStatus.COMPLETED || booking.getStatus() == TestDriveStatus.CANCELLED) {
            throw new IllegalStateTransitionException("Lịch hẹn đã kết thúc, không thể đổi trạng thái.");
        }
        booking.setStatus(newStatus);
        testDriveRepository.save(booking);

        if (newStatus == TestDriveStatus.CONFIRMED) {
            new TestDriveReminderNotification(
                    inAppChannel, booking.getVehicle().getName(), booking.getScheduledAt()
            ).sendTo(booking.getUser());
            new TestDriveReminderNotification(
                    emailChannel, booking.getVehicle().getName(), booking.getScheduledAt()
            ).sendTo(booking.getUser());
        }
    }

    private TestDriveDto toDto(TestDrive td) {
        boolean cancellable = td.getStatus() == TestDriveStatus.PENDING || td.getStatus() == TestDriveStatus.CONFIRMED;
        return new TestDriveDto(
                td.getId(),
                td.getVehicle().getId(),
                td.getVehicle().getName(),
                td.getUser().getFullName(),
                td.getUser().getEmail(),
                td.getUser().getPhone(),
                td.getScheduledAt(),
                td.getStatus(),
                td.getStatus().getDisplayName(),
                cancellable
        );
    }
}
