package com.motoshop;

import com.motoshop.dto.CheckoutRequest;
import com.motoshop.dto.OrderConfirmationDto;
import com.motoshop.model.entity.AdminActionLog;
import com.motoshop.model.entity.TestDrive;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.Role;
import com.motoshop.model.enums.TestDriveStatus;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.structural.facade.CheckoutFacade;
import com.motoshop.repository.AdminActionLogRepository;
import com.motoshop.repository.CategoryRepository;
import com.motoshop.repository.NotificationRepository;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.PromotionRepository;
import com.motoshop.repository.TestDriveRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.repository.VehicleVariantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu tich hop toan bo chuc nang Giai doan 7:
 * phan quyen Staff/Admin, xu ly don, lich lai thu, khuyen mai, Command/undo, bao cao HTML & CSV.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class Phase7AdminIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CheckoutFacade checkoutFacade;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private VehicleRepository vehicleRepository;
    @Autowired
    private VehicleVariantRepository variantRepository;
    @Autowired
    private TestDriveRepository testDriveRepository;
    @Autowired
    private PromotionRepository promotionRepository;
    @Autowired
    private AdminActionLogRepository actionLogRepository;
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void roleAccessControlSeparatesCustomerStaffAndAdmin() throws Exception {
        mockMvc.perform(get("/admin/orders").with(user("an.nguyen@motoshop.vn").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/promotions").with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/reports/revenue").with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/orders").with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/admin/reports/revenue").with(user("admin@motoshop.vn").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void staffCanProcessOrderLifecycleAndGenerateReports() throws Exception {
        VehicleVariant variant = variantRepository.findBySku("HND-WAV-RED").orElseThrow();
        OrderConfirmationDto order = checkoutFacade.placeOrder(new CheckoutRequest(
                "an.nguyen@motoshop.vn",
                List.of(new CheckoutRequest.CartItemLine(variant.getId(), 1)),
                "HA_NOI",
                List.of(),
                null,
                null,
                false,
                null,
                PaymentMethod.VNPAY
        ));

        mockMvc.perform(post("/admin/orders/" + order.orderId() + "/confirm")
                        .with(user("staff@motoshop.vn").roles("STAFF"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertEquals(OrderStatus.CONFIRMED, orderRepository.findById(order.orderId()).orElseThrow().getStatus());

        mockMvc.perform(post("/admin/orders/" + order.orderId() + "/deposit")
                        .with(user("staff@motoshop.vn").roles("STAFF"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/admin/orders/" + order.orderId() + "/ready")
                        .with(user("staff@motoshop.vn").roles("STAFF"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/admin/orders/" + order.orderId() + "/deliver")
                        .with(user("staff@motoshop.vn").roles("STAFF"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertEquals(OrderStatus.DELIVERED, orderRepository.findById(order.orderId()).orElseThrow().getStatus());

        mockMvc.perform(get("/admin/reports/revenue").with(user("admin@motoshop.vn").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Báo cáo doanh thu đơn hàng")));

        mockMvc.perform(get("/admin/reports/top-selling/csv").with(user("admin@motoshop.vn").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("text/csv")))
                .andExpect(content().string(containsString("Báo cáo xe bán chạy")));
    }

    @Test
    void customerBooksTestDriveAndStaffConfirmsSendingBridgeNotification() throws Exception {
        Vehicle activeVehicle = vehicleRepository.findByStatus(VehicleStatus.ACTIVE).get(0);
        User customer = userRepository.findByEmail("an.nguyen@motoshop.vn").orElseThrow();
        int notifBefore = notificationRepository.findByUserIdOrderBySentAtDesc(customer.getId()).size();

        String futureTime = LocalDateTime.now().plusDays(3).withHour(10).withMinute(0).withSecond(0).withNano(0).toString();
        mockMvc.perform(post("/test-drive")
                        .with(user("an.nguyen@motoshop.vn").roles("CUSTOMER"))
                        .with(csrf())
                        .param("vehicleId", String.valueOf(activeVehicle.getId()))
                        .param("scheduledAt", futureTime))
                .andExpect(status().is3xxRedirection());

        List<TestDrive> bookings = testDriveRepository.findByUserIdOrderByScheduledAtDesc(customer.getId());
        assertFalse(bookings.isEmpty());
        TestDrive latest = bookings.get(0);

        mockMvc.perform(post("/admin/test-drives/" + latest.getId() + "/status")
                        .with(user("staff@motoshop.vn").roles("STAFF"))
                        .with(csrf())
                        .param("status", "CONFIRMED"))
                .andExpect(status().is3xxRedirection());

        assertEquals(TestDriveStatus.CONFIRMED, testDriveRepository.findById(latest.getId()).orElseThrow().getStatus());
        assertTrue(notificationRepository.findByUserIdOrderBySentAtDesc(customer.getId()).size() > notifBefore);
    }

    @Test
    void adminCreatesPromotionAndExecutesUndoableCommands() throws Exception {
        mockMvc.perform(post("/admin/promotions")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .with(csrf())
                        .param("code", "PHASE7SALE")
                        .param("type", "FIXED")
                        .param("promoValue", "1500000")
                        .param("validFrom", "2026-01-01")
                        .param("validTo", "2027-12-31")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection());

        assertTrue(promotionRepository.findByCodeIgnoreCase("PHASE7SALE").isPresent());

        VehicleVariant variant = variantRepository.findBySku("HND-WAV-RED").orElseThrow();
        Vehicle vehicle = variant.getVehicle();
        BigDecimal originalPrice = vehicle.getBasePrice();
        int originalStock = variant.getStockQty();

        mockMvc.perform(post("/admin/stock/vehicles/" + vehicle.getId() + "/price")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .with(csrf())
                        .param("basePrice", "25500000"))
                .andExpect(status().is3xxRedirection());

        assertEquals(0, new BigDecimal("25500000").compareTo(vehicleRepository.findById(vehicle.getId()).orElseThrow().getBasePrice()));

        mockMvc.perform(post("/admin/stock/variants/" + variant.getId())
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .with(csrf())
                        .param("stockQty", "25"))
                .andExpect(status().is3xxRedirection());

        assertEquals(25, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());

        List<AdminActionLog> logs = actionLogRepository.findAllByOrderByExecutedAtDescIdDesc();
        assertTrue(logs.size() >= 2);

        // Undo stock then undo price
        mockMvc.perform(post("/admin/action-log/undo")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertEquals(originalStock, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());

        mockMvc.perform(post("/admin/action-log/undo")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertEquals(0, originalPrice.compareTo(vehicleRepository.findById(vehicle.getId()).orElseThrow().getBasePrice()));
    }

    @Test
    void adminManagesCategoriesAndUsersWithRoleGuards() throws Exception {
        mockMvc.perform(get("/admin/categories").with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/users").with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isForbidden());

        long beforeCount = categoryRepository.count();
        mockMvc.perform(post("/admin/categories")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .with(csrf())
                        .param("name", "Xe thể thao demo"))
                .andExpect(status().is3xxRedirection());
        assertEquals(beforeCount + 1, categoryRepository.count());

        User customer = userRepository.findByEmail("binh.tran@motoshop.vn").orElseThrow();
        mockMvc.perform(get("/admin/users").with(user("admin@motoshop.vn").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("binh.tran@motoshop.vn")));

        mockMvc.perform(post("/admin/users/" + customer.getId() + "/role")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .with(csrf())
                        .param("role", "STAFF"))
                .andExpect(status().is3xxRedirection());
        assertEquals(Role.STAFF, userRepository.findById(customer.getId()).orElseThrow().getRole());

        mockMvc.perform(post("/admin/users/" + customer.getId() + "/toggle-enabled")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertFalse(userRepository.findById(customer.getId()).orElseThrow().isEnabled());
    }
}
