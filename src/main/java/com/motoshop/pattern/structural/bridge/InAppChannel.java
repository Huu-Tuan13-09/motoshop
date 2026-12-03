package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.NotificationChannel;
import com.motoshop.repository.NotificationRepository;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

/**
 * ConcreteImplementor gui thong bao trong ung dung (In-App).
 */
@Component
public class InAppChannel extends AbstractPersistentMessageChannel {

    public InAppChannel(NotificationRepository notificationRepository) {
        super(notificationRepository);
    }

    @Override
    public NotificationChannel getChannelType() {
        return NotificationChannel.IN_APP;
    }

    @Override
    protected void logDispatch(User recipient, String title, String content, Logger log) {
        log.info("[IN-APP] User={} | Title={} | Content={}", recipient.getEmail(), title, content);
    }
}
