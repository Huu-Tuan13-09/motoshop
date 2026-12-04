package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.NotificationChannel;
import com.motoshop.repository.NotificationRepository;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import java.util.UUID;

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
    protected DispatchResult dispatch(User recipient, String title, String content, Logger log) {
        String id = "INAPP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.debug("Persisted IN_APP notification {} for {}", id, recipient.getEmail());
        return new DispatchResult("DELIVERED", id);
    }
}
