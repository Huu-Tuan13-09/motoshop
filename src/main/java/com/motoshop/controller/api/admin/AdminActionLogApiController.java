package com.motoshop.controller.api.admin;

import com.motoshop.dto.AdminActionLogDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.service.AdminActionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * RESTful API nhat ky thao tac Admin va hoan tac bang Command (Cursor Pagination).
 */
@RestController
@RequestMapping("/api/v1/admin/action-logs")
public class AdminActionLogApiController {

    private final AdminActionService adminActionService;

    public AdminActionLogApiController(AdminActionService adminActionService) {
        this.adminActionService = adminActionService;
    }

    @GetMapping
    public ResponseEntity<CursorPageDto<AdminActionLogDto>> listLogs(
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(adminActionService.listActionLogsCursor(cursor, limit));
    }

    @PostMapping("/undo")
    public ResponseEntity<Map<String, String>> undoLatest() {
        String desc = adminActionService.undoLatestAction();
        return ResponseEntity.ok(Map.of("message", "Đã hoàn tác lệnh gần nhất: " + desc));
    }

    @PostMapping("/{id}/undo")
    public ResponseEntity<Map<String, String>> undoById(@PathVariable Long id) {
        String desc = adminActionService.undoActionById(id);
        return ResponseEntity.ok(Map.of("message", "Đã hoàn tác lệnh #" + id + ": " + desc));
    }
}
