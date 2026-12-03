package com.motoshop.service;

import com.motoshop.dto.NotificationDto;
import java.util.List;

/**
 * Nghiep vu tra cuu thong bao cua nguoi dung.
 */
public interface NotificationService {

    List<NotificationDto> getNotificationsForUser(String email);
}
