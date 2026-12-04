package com.motoshop.dto;

import com.motoshop.model.enums.Role;

public record UserDto(
        Long id,
        String email,
        String fullName,
        String phone,
        Role role,
        boolean enabled
) {
}
