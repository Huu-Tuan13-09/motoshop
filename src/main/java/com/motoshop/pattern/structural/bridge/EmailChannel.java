package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.NotificationChannel;
import com.motoshop.repository.NotificationRepository;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * ConcreteImplementor gui Email thuc te qua SMTP (JavaMailSender).
 */
@Component
public class EmailChannel extends AbstractPersistentMessageChannel {

    private final JavaMailSender mailSender;
    private final String smtpHost;
    private final String fromAddress;

    public EmailChannel(NotificationRepository notificationRepository,
                        ObjectProvider<JavaMailSender> mailSenderProvider,
                        @Value("${spring.mail.host:}") String smtpHost,
                        @Value("${motoshop.mail.from:no-reply@motoshop.vn}") String fromAddress) {
        super(notificationRepository);
        this.mailSender = mailSenderProvider.getIfAvailable();
        this.smtpHost = smtpHost != null ? smtpHost.trim() : "";
        this.fromAddress = fromAddress != null ? fromAddress.trim() : "no-reply@motoshop.vn";
    }

    @Override
    public NotificationChannel getChannelType() {
        return NotificationChannel.EMAIL;
    }

    @Override
    protected DispatchResult dispatch(User recipient, String title, String content, Logger log) {
        if (mailSender == null || smtpHost.isBlank()) {
            log.warn("SMTP chưa được cấu hình (SMTP_HOST trống); bỏ qua gửi email tới {}", recipient.getEmail());
            return new DispatchResult("SMTP_NOT_CONFIGURED", null);
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, false, StandardCharsets.UTF_8.name());
            helper.setFrom(fromAddress);
            helper.setTo(recipient.getEmail());
            helper.setSubject(title);
            helper.setText(content, false);
            mailSender.send(mimeMessage);

            String msgId = mimeMessage.getMessageID() != null
                    ? mimeMessage.getMessageID()
                    : "SMTP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            log.info("Đã gửi email SMTP tới {} (messageId={})", recipient.getEmail(), msgId);
            return new DispatchResult("SENT", msgId);
        } catch (Exception ex) {
            log.error("Gửi email SMTP thất bại tới {}: {}", recipient.getEmail(), ex.getMessage());
            return new DispatchResult("FAILED", null);
        }
    }
}
