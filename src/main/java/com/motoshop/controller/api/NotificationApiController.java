package com.motoshop.controller.api;

import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.NotificationDto;
import com.motoshop.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

/**
 * RESTful API thong bao nguoi dung voi Cursor Pagination.
 */
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationApiController {

    private final NotificationService notificationService;

    public NotificationApiController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<CursorPageDto<NotificationDto>> list(
            Principal principal,
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "15") int limit) {
        return ResponseEntity.ok(notificationService.getNotificationsCursor(principal.getName(), cursor, limit));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<Map<String, String>> markRead(@PathVariable Long id, Principal principal) {
        notificationService.markAsRead(id, principal.getName());
        return ResponseEntity.ok(Map.of("message", "Đã đánh dấu đã đọc."));
    }

    @PostMapping("/read-all")
    public ResponseEntity<Map<String, String>> markAllRead(Principal principal) {
        notificationService.markAllAsRead(principal.getName());
        return ResponseEntity.ok(Map.of("message", "Đã đánh dấu tất cả thông báo là đã đọc."));
    }
}
