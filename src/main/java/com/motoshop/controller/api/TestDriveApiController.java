package com.motoshop.controller.api;

import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.TestDriveDto;
import com.motoshop.dto.TestDriveForm;
import com.motoshop.service.TestDriveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/**
 * RESTful API dat lich lai thu xe cho khach hang.
 */
@RestController
@RequestMapping("/api/v1/test-drives")
public class TestDriveApiController {

    private final TestDriveService testDriveService;

    public TestDriveApiController(TestDriveService testDriveService) {
        this.testDriveService = testDriveService;
    }

    @GetMapping("/options")
    public ResponseEntity<List<TestDriveService.VehicleOption>> vehicleOptions() {
        return ResponseEntity.ok(testDriveService.listActiveVehicleOptions());
    }

    @GetMapping
    public ResponseEntity<CursorPageDto<TestDriveDto>> myBookings(
            Principal principal,
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(testDriveService.getBookingsForCustomerCursor(principal.getName(), cursor, limit));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> book(@Valid @RequestBody TestDriveForm form, Principal principal) {
        Long id = testDriveService.bookTestDrive(principal.getName(), form);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", id,
                "message", "Đã đặt lịch lái thử #" + id + " thành công."
        ));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Map<String, String>> cancel(@PathVariable Long id, Principal principal) {
        testDriveService.cancelByCustomer(id, principal.getName());
        return ResponseEntity.ok(Map.of("message", "Đã hủy lịch hẹn lái thử #" + id + "."));
    }
}
