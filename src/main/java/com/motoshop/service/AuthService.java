package com.motoshop.service;

import com.motoshop.dto.AuthResponse;
import com.motoshop.dto.ChangePasswordRequest;
import com.motoshop.dto.ForgotPasswordRequest;
import com.motoshop.dto.LoginRequest;
import com.motoshop.dto.RegisterRequest;
import com.motoshop.dto.ResetPasswordRequest;
import com.motoshop.dto.UpdateProfileRequest;
import com.motoshop.dto.UserDto;
import com.motoshop.model.entity.User;

/**
 * Nghiep vu xac thuc JWT, dang ky, ho so ca nhan va dat lai mat khau.
 */
public interface AuthService {
    User registerCustomer(RegisterRequest request);
    AuthResponse registerAndAuthenticate(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserDto getCurrentUser(String email);
    UserDto updateProfile(String email, UpdateProfileRequest request);
    void changePassword(String email, ChangePasswordRequest request);
    void requestPasswordReset(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
}
