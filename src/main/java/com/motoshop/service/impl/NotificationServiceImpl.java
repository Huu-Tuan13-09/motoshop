package com.motoshop.service.impl;

import com.motoshop.dto.NotificationDto;
import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.model.entity.User;
import com.motoshop.repository.NotificationRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Cai dat dich vu tra cuu thong bao nguoi dung.
 */
@Service
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<NotificationDto> getNotificationsForUser(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        return notificationRepository.findByUserIdOrderBySentAtDesc(user.getId())
                .stream()
                .map(n -> new NotificationDto(
                        n.getId(),
                        n.getChannel(),
                        n.getTitle(),
                        n.getContent(),
                        n.getSentAt()
                ))
                .toList();
    }
}
