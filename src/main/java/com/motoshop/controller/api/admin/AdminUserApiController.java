package com.motoshop.controller.api.admin;

import com.motoshop.dto.AdminUserRowDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.model.enums.Role;
import com.motoshop.service.AdminUserService;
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

import java.security.Principal;
import java.util.Map;

/**
 * RESTful API quan tri tai khoan va phan quyen RBAC (chi Admin, Cursor Pagination).
 */
@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserApiController {

    private final AdminUserService adminUserService;

    public AdminUserApiController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public ResponseEntity<CursorPageDto<AdminUserRowDto>> listUsers(
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(adminUserService.listUsersCursor(cursor, limit));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<Map<String, String>> updateRole(@PathVariable Long id,
                                                          @Valid @RequestBody UpdateRoleRequest body,
                                                          Principal principal) {
        adminUserService.updateUserRole(id, body.role(), principal.getName());
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật vai trò người dùng #" + id + "."));
    }

    @PatchMapping("/{id}/toggle-enabled")
    public ResponseEntity<Map<String, String>> toggleEnabled(@PathVariable Long id, Principal principal) {
        adminUserService.toggleUserEnabled(id, principal.getName());
        return ResponseEntity.ok(Map.of("message", "Đã đổi trạng thái hoạt động tài khoản #" + id + "."));
    }

    public record UpdateRoleRequest(@NotNull(message = "Thiếu vai trò mới") Role role) {
    }
}
