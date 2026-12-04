package com.motoshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Du lieu cap nhat thong tin ca nhan cho tai khoan da dang nhap.
 */
public record UpdateProfileRequest(
        @NotBlank(message = "Vui lòng nhập họ và tên")
        @Size(max = 120, message = "Họ tên tối đa 120 ký tự")
        String fullName,

        @NotBlank(message = "Vui lòng nhập số điện thoại")
        @Pattern(regexp = "^0[0-9]{8,10}$", message = "Số điện thoại phải bắt đầu bằng 0 và gồm 9–11 chữ số")
        String phone
) {
}
