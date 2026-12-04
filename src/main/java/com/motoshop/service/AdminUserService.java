package com.motoshop.service;

import com.motoshop.dto.AdminUserRowDto;
import com.motoshop.model.enums.Role;

import java.util.List;

/**
 * Nghiep vu quan tri nguoi dung (xem, doi vai tro, khoa/mo tai khoan).
 */
public interface AdminUserService {

    List<AdminUserRowDto> listAllUsers();

    void updateUserRole(Long userId, Role newRole, String actorEmail);

    void toggleUserEnabled(Long userId, String actorEmail);
}
