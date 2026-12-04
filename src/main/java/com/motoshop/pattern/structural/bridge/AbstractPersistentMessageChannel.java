package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.Notification;
import com.motoshop.model.entity.User;
import com.motoshop.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

/**
 * Lop co so dung chung cho cac kenh gui thong bao: thuc thi gui thuc te va luu trang thai vao DB.
 */
abstract class AbstractPersistentMessageChannel implements MessageChannel {

    private static final Logger log = LoggerFactory.getLogger(AbstractPersistentMessageChannel.class);

    private final NotificationRepository notificationRepository;

    protected AbstractPersistentMessageChannel(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void send(User recipient, String title, String content) {
        if (recipient == null) {
            throw new IllegalArgumentException("Người nhận thông báo không được null");
        }

        DispatchResult result = dispatch(recipient, title, content, log);

        Notification entity = new Notification();
        entity.setUser(recipient);
        entity.setChannel(getChannelType());
        entity.setTitle(title);
        entity.setContent(content);
        entity.setSentAt(LocalDateTime.now());
        entity.setRead(false);
        entity.setDeliveryStatus(result.status());
        entity.setProviderMessageId(result.messageId());
        notificationRepository.save(entity);
    }

    protected abstract DispatchResult dispatch(User recipient, String title, String content, Logger log);

    protected record DispatchResult(String status, String messageId) {
    }
}
