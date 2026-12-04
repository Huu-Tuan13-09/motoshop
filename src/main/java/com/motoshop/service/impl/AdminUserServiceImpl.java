package com.motoshop.service.impl;

import com.motoshop.dto.AdminUserRowDto;
import com.motoshop.dto.CursorPageDto;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.User;
import com.motoshop.model.enums.Role;
import com.motoshop.repository.UserRepository;
import com.motoshop.service.AdminUserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Cai dat quan tri nguoi dung va phan quyen tai khoan (ho tro Cursor Pagination).
 */
@Service
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;

    public AdminUserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserRowDto> listAllUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::toRowDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageDto<AdminUserRowDto> listUsersCursor(Long cursor, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<AdminUserRowDto> fetched = userRepository
                .findCursorAsc(cursor, PageRequest.of(0, safeLimit + 1))
                .stream()
                .map(this::toRowDto)
                .toList();
        return CursorPageDto.of(fetched, safeLimit, AdminUserRowDto::id);
    }

    @Override
    @Transactional
    public void updateUserRole(Long userId, Role newRole, String actorEmail) {
        User target = findOrThrow(userId);
        if (target.getEmail().equalsIgnoreCase(actorEmail) && newRole != Role.ADMIN) {
            throw new IllegalStateException("Không thể tự hạ quyền tài khoản Admin đang đăng nhập.");
        }
        target.setRole(newRole);
        userRepository.save(target);
    }

    @Override
    @Transactional
    public void toggleUserEnabled(Long userId, String actorEmail) {
        User target = findOrThrow(userId);
        if (target.getEmail().equalsIgnoreCase(actorEmail)) {
            throw new IllegalStateException("Không thể tự khóa tài khoản đang đăng nhập.");
        }
        target.setEnabled(!target.isEnabled());
        userRepository.save(target);
    }

    private AdminUserRowDto toRowDto(User u) {
        return new AdminUserRowDto(
                u.getId(),
                u.getEmail(),
                u.getFullName(),
                u.getPhone(),
                u.getRole(),
                formatRole(u.getRole()),
                u.isEnabled()
        );
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng #" + id));
    }

    private String formatRole(Role role) {
        return switch (role) {
            case ADMIN -> "Quản trị viên (Admin)";
            case STAFF -> "Nhân viên (Staff)";
            case CUSTOMER -> "Khách hàng (Customer)";
            case GUEST -> "Khách vãng lai (Guest)";
        };
    }
}
