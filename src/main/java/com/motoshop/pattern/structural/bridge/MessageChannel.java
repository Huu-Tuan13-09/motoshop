package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.NotificationChannel;

/**
 * Implementor interface trong pattern Bridge dinh nghia kenh gui thong bao.
 */
public interface MessageChannel {

    NotificationChannel getChannelType();

    void send(User recipient, String title, String content);
}
