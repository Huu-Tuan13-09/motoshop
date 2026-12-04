package com.motoshop.service;

import com.motoshop.dto.CursorPageDto;
import com.motoshop.dto.NotificationDto;
import java.util.List;

/**
 * Nghiep vu tra cuu va danh dau da doc thong bao cua nguoi dung.
 */
public interface NotificationService {

    List<NotificationDto> getNotificationsForUser(String email);

    CursorPageDto<NotificationDto> getNotificationsCursor(String email, Long cursor, int limit);

    void markAsRead(Long id, String email);

    void markAllAsRead(String email);
}
