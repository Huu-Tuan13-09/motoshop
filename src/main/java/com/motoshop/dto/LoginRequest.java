package com.motoshop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Vui lòng nhập email")
        @Email(message = "Định dạng email không hợp lệ")
        String email,

        @NotBlank(message = "Vui lòng nhập mật khẩu")
        String password
) {
}
