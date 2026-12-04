package com.motoshop.dto;

import com.motoshop.model.enums.Role;

/**
 * Dong du lieu nguoi dung trong trang quan tri Admin Users.
 */
public record AdminUserRowDto(
        Long id,
        String email,
        String fullName,
        String phone,
        Role role,
        String roleLabel,
        boolean enabled
) {
}
