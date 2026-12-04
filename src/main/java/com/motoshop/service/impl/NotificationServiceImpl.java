package com.motoshop.service.impl;

import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.NotificationDto;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.Notification;
import com.motoshop.model.entity.User;
import com.motoshop.repository.NotificationRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.service.NotificationService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Cai dat dich vu tra cuu thong bao nguoi dung voi Cursor Pagination.
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getNotificationsForUser(String email) {
        User user = findUser(email);
        return notificationRepository.findByUserIdOrderBySentAtDesc(user.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageDto<NotificationDto> getNotificationsCursor(String email, Long cursor, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        User user = findUser(email);
        List<NotificationDto> fetched = notificationRepository
                .findCursorByUserId(user.getId(), cursor, PageRequest.of(0, safeLimit + 1))
                .stream()
                .map(this::toDto)
                .toList();
        return CursorPageDto.of(fetched, safeLimit, NotificationDto::id);
    }

    @Override
    @Transactional
    public void markAsRead(Long id, String email) {
        User user = findUser(email);
        notificationRepository.markAsRead(id, user.getId());
    }

    @Override
    @Transactional
    public void markAllAsRead(String email) {
        User user = findUser(email);
        notificationRepository.markAllAsRead(user.getId());
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
    }

    private NotificationDto toDto(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getChannel(),
                n.getTitle(),
                n.getContent(),
                n.getSentAt(),
                n.isRead(),
                n.getDeliveryStatus()
        );
    }
}
