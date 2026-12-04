package com.motoshop.controller.api.admin;

import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.TestDriveDto;
import com.motoshop.model.enums.TestDriveStatus;
import com.motoshop.service.TestDriveService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * RESTful API quan ly lich lai thu cho Staff va Admin (Cursor Pagination).
 */
@RestController
@RequestMapping("/api/v1/admin/test-drives")
public class AdminTestDriveApiController {

    private final TestDriveService testDriveService;

    public AdminTestDriveApiController(TestDriveService testDriveService) {
        this.testDriveService = testDriveService;
    }

    @GetMapping
    public ResponseEntity<CursorPageDto<TestDriveDto>> listBookings(
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "15") int limit) {
        return ResponseEntity.ok(testDriveService.listAllBookingsCursor(cursor, limit));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, String>> updateStatus(@PathVariable Long id,
                                                            @Valid @RequestBody UpdateStatusRequest body) {
        testDriveService.updateStatus(id, body.status());
        return ResponseEntity.ok(Map.of(
                "message", "Đã cập nhật lịch lái thử #" + id + " sang trạng thái " + body.status().getDisplayName() + "."
        ));
    }

    public record UpdateStatusRequest(@NotNull TestDriveStatus status) {
    }
}
