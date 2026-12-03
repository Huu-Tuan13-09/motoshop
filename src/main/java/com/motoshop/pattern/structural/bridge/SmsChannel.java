package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.NotificationChannel;
import com.motoshop.repository.NotificationRepository;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

/**
 * ConcreteImplementor gui thong bao qua SMS (mo phong ghi log + luu DB).
 */
@Component
public class SmsChannel extends AbstractPersistentMessageChannel {

    public SmsChannel(NotificationRepository notificationRepository) {
        super(notificationRepository);
    }

    @Override
    public NotificationChannel getChannelType() {
        return NotificationChannel.SMS;
    }

    @Override
    protected void logDispatch(User recipient, String title, String content, Logger log) {
        log.info("[MOCK SMS] Phone={} | Title={} | Content={}", recipient.getPhone(), title, content);
    }
}
