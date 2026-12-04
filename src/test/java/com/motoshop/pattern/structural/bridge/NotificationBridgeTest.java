package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.NotificationChannel;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.repository.NotificationRepository;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit test cho pattern Bridge voi kenh SMTP (JavaMailSender), SMS REST va In-App thuc te.
 */
@ExtendWith(MockitoExtension.class)
class NotificationBridgeTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private JavaMailSender mailSender;
    @Mock
    private ObjectProvider<JavaMailSender> mailSenderProvider;

    private List<MessageChannel> channels;

    @BeforeEach
    void setUp() {
        when(mailSenderProvider.getIfAvailable()).thenReturn(mailSender);
        when(mailSender.createMimeMessage()).thenAnswer(inv -> new MimeMessage(Session.getInstance(new Properties())));

        channels = List.of(
                new EmailChannel(notificationRepository, mailSenderProvider, "smtp.motoshop.vn", "no-reply@motoshop.vn"),
                new SmsChannel(notificationRepository, RestClient.create(), "", "", "MotoShop"),
                new InAppChannel(notificationRepository)
        );
    }

    @Test
    void allCombinationsOfNotificationsAndChannelsWorkIndependently() {
        User recipient = new User();
        recipient.setEmail("khach@motoshop.vn");
        recipient.setPhone("0912345678");

        for (MessageChannel channel : channels) {
            new OrderStatusNotification(channel, 42L, OrderStatus.CONFIRMED).sendTo(recipient);
            new TestDriveReminderNotification(channel, "Honda SH 160i", LocalDateTime.of(2026, 12, 10, 9, 30))
                    .sendTo(recipient);
            new LowStockAlertNotification(channel, "Yamaha Exciter 155", "Trắng", "YMH-EXC-WHT", 2)
                    .sendTo(recipient);
        }

        verify(mailSender, times(3)).send(any(MimeMessage.class));

        ArgumentCaptor<com.motoshop.model.entity.Notification> captor =
                ArgumentCaptor.forClass(com.motoshop.model.entity.Notification.class);
        verify(notificationRepository, times(9)).save(captor.capture());

        List<com.motoshop.model.entity.Notification> saved = captor.getAllValues();
        assertEquals(9, saved.size());
        assertEquals(3, saved.stream().filter(n -> n.getChannel() == NotificationChannel.EMAIL && "SENT".equals(n.getDeliveryStatus())).count());
        assertEquals(3, saved.stream().filter(n -> n.getChannel() == NotificationChannel.SMS).count());
        assertEquals(3, saved.stream().filter(n -> n.getChannel() == NotificationChannel.IN_APP && "DELIVERED".equals(n.getDeliveryStatus())).count());
    }
}
