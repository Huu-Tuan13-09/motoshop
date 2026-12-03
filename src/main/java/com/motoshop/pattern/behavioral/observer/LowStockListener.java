package com.motoshop.pattern.behavioral.observer;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.Role;
import com.motoshop.pattern.structural.bridge.EmailChannel;
import com.motoshop.pattern.structural.bridge.InAppChannel;
import com.motoshop.pattern.structural.bridge.LowStockAlertNotification;
import com.motoshop.repository.UserRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Observer canh bao toi tat ca quan tri vien (Admin) qua Bridge khi ton kho thap.
 */
@Component
public class LowStockListener {

    private final UserRepository userRepository;
    private final InAppChannel inAppChannel;
    private final EmailChannel emailChannel;

    public LowStockListener(UserRepository userRepository,
                            InAppChannel inAppChannel,
                            EmailChannel emailChannel) {
        this.userRepository = userRepository;
        this.inAppChannel = inAppChannel;
        this.emailChannel = emailChannel;
    }

    @EventListener
    public void onLowStock(LowStockEvent event) {
        List<User> admins = userRepository.findByRole(Role.ADMIN);
        for (User admin : admins) {
            new LowStockAlertNotification(
                    inAppChannel, event.vehicleName(), event.colorName(), event.sku(), event.remainingQty()
            ).sendTo(admin);
            new LowStockAlertNotification(
                    emailChannel, event.vehicleName(), event.colorName(), event.sku(), event.remainingQty()
            ).sendTo(admin);
        }
    }
}
