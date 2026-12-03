package com.motoshop.service;

import com.motoshop.dto.RegisterRequest;
import com.motoshop.model.entity.User;

/**
 * Nghiep vu dang ky tai khoan nguoi dung.
 */
public interface AuthService {
    User registerCustomer(RegisterRequest request);
}
