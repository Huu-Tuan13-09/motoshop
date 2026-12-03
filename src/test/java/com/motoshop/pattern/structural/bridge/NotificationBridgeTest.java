package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.NotificationChannel;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit test cho pattern Bridge: kiem tra toan bo 3 loai thong bao x 3 kenh gui = 9 to hop.
 */
@ExtendWith(MockitoExtension.class)
class NotificationBridgeTest {

    @Mock
    private NotificationRepository notificationRepository;

    private List<MessageChannel> channels;

    @BeforeEach
    void setUp() {
        channels = List.of(
                new EmailChannel(notificationRepository),
                new SmsChannel(notificationRepository),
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

        ArgumentCaptor<com.motoshop.model.entity.Notification> captor =
                ArgumentCaptor.forClass(com.motoshop.model.entity.Notification.class);
        verify(notificationRepository, times(9)).save(captor.capture());

        List<com.motoshop.model.entity.Notification> saved = captor.getAllValues();
        assertEquals(9, saved.size());

        // Kiem tra dung kenh va noi dung cho 3 loai thong bao
        assertEquals(3, saved.stream().filter(n -> n.getChannel() == NotificationChannel.EMAIL).count());
        assertEquals(3, saved.stream().filter(n -> n.getChannel() == NotificationChannel.SMS).count());
        assertEquals(3, saved.stream().filter(n -> n.getChannel() == NotificationChannel.IN_APP).count());

        assertTrue(saved.get(0).getTitle().contains("#42"));
        assertTrue(saved.get(0).getContent().contains("Đã xác nhận"));
        assertTrue(saved.get(1).getTitle().contains("lái thử"));
        assertTrue(saved.get(1).getContent().contains("10/12/2026 09:30"));
        assertTrue(saved.get(2).getTitle().contains("tồn kho thấp"));
        assertTrue(saved.get(2).getContent().contains("YMH-EXC-WHT"));
    }
}
