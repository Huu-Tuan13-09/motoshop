package com.motoshop;

import com.motoshop.dto.CheckoutRequest;
import com.motoshop.dto.OrderConfirmationDto;
import com.motoshop.model.entity.Notification;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.pattern.structural.facade.CheckoutFacade;
import com.motoshop.repository.NotificationRepository;
import com.motoshop.repository.OrderStatusHistoryRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.repository.VehicleVariantRepository;
import com.motoshop.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu tich hop Observer + Bridge qua REST API /api/v1/notifications.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class ObserverBridgeIntegrationTest {

    @Autowired
    private CheckoutFacade checkoutFacade;
    @Autowired
    private OrderService orderService;
    @Autowired
    private VehicleVariantRepository variantRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private OrderStatusHistoryRepository historyRepository;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void lowStockOrderAlertsAdminAndStatusChangeLogsHistoryRestoresStockAndNotifiesCustomer() throws Exception {
        VehicleVariant lowStockVariant = variantRepository.findBySku("YMH-EXC-WHT").orElseThrow();
        int initialStock = lowStockVariant.getStockQty();
        User customer = userRepository.findByEmail("an.nguyen@motoshop.vn").orElseThrow();
        User admin = userRepository.findByEmail("admin@motoshop.vn").orElseThrow();

        int customerNotifBefore = notificationRepository.findByUserIdOrderBySentAtDesc(customer.getId()).size();
        int adminNotifBefore = notificationRepository.findByUserIdOrderBySentAtDesc(admin.getId()).size();

        OrderConfirmationDto confirmation = checkoutFacade.placeOrder(new CheckoutRequest(
                customer.getEmail(),
                List.of(new CheckoutRequest.CartItemLine(lowStockVariant.getId(), 1)),
                "HA_NOI",
                List.of(),
                null,
                null,
                false,
                null,
                PaymentMethod.CASH_AT_STORE
        ));

        List<Notification> customerNotifsAfterCreate =
                notificationRepository.findByUserIdOrderBySentAtDesc(customer.getId());
        assertTrue(customerNotifsAfterCreate.size() > customerNotifBefore);

        List<Notification> adminNotifsAfterCreate =
                notificationRepository.findByUserIdOrderBySentAtDesc(admin.getId());
        assertTrue(adminNotifsAfterCreate.size() > adminNotifBefore);
        assertTrue(adminNotifsAfterCreate.stream()
                .anyMatch(n -> n.getTitle().contains("Cảnh báo tồn kho thấp") && n.getContent().contains("YMH-EXC-WHT")));

        mockMvc.perform(get("/api/v1/notifications").with(user(admin.getEmail()).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].title", containsString("Cảnh báo")));

        orderService.transitionOrderStatus(confirmation.orderId(), OrderStatus.CONFIRMED, "staff@motoshop.vn");
        assertEquals(2, historyRepository.findByOrderIdOrderByChangedAtAsc(confirmation.orderId()).size());

        orderService.transitionOrderStatus(confirmation.orderId(), OrderStatus.CANCELLED, "staff@motoshop.vn");
        assertEquals(3, historyRepository.findByOrderIdOrderByChangedAtAsc(confirmation.orderId()).size());
        assertEquals(initialStock, variantRepository.findById(lowStockVariant.getId()).orElseThrow().getStockQty());
    }
}
