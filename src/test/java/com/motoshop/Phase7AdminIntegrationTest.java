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
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu tich hop Admin REST API:
 * RBAC, Cursor Pagination + @EntityGraph, State, TestDrive + Bridge, Command/LIFO Undo, Report Template Method.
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
        mockMvc.perform(get("/api/v1/admin/orders").with(user("an.nguyen@motoshop.vn").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/promotions").with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/reports/revenue").with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/orders").with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/reports/revenue").with(user("admin@motoshop.vn").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void staffCanProcessOrderLifecycleAndAdminGeneratesReports() throws Exception {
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
                PaymentMethod.CASH_AT_STORE
        ));

        mockMvc.perform(post("/api/v1/admin/orders/" + order.orderId() + "/confirm")
                        .with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isOk());
        assertEquals(OrderStatus.CONFIRMED, orderRepository.findById(order.orderId()).orElseThrow().getStatus());

        mockMvc.perform(post("/api/v1/admin/orders/" + order.orderId() + "/deposit")
                        .with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/orders/" + order.orderId() + "/ready")
                        .with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/orders/" + order.orderId() + "/deliver")
                        .with(user("staff@motoshop.vn").roles("STAFF")))
                .andExpect(status().isOk());

        assertEquals(OrderStatus.DELIVERED, orderRepository.findById(order.orderId()).orElseThrow().getStatus());

        mockMvc.perform(get("/api/v1/admin/reports/revenue").with(user("admin@motoshop.vn").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Báo cáo doanh thu đơn hàng"));

        mockMvc.perform(get("/api/v1/admin/reports/top-selling/csv").with(user("admin@motoshop.vn").roles("ADMIN")))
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
        String body = String.format("{\"vehicleId\":%d,\"scheduledAt\":\"%s\"}", activeVehicle.getId(), futureTime);
        mockMvc.perform(post("/api/v1/test-drives")
                        .with(user("an.nguyen@motoshop.vn").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        List<TestDrive> bookings = testDriveRepository.findByUserIdOrderByScheduledAtDesc(customer.getId());
        assertFalse(bookings.isEmpty());
        TestDrive latest = bookings.get(0);

        mockMvc.perform(patch("/api/v1/admin/test-drives/" + latest.getId() + "/status")
                        .with(user("staff@motoshop.vn").roles("STAFF"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CONFIRMED\"}"))
                .andExpect(status().isOk());

        assertEquals(TestDriveStatus.CONFIRMED, testDriveRepository.findById(latest.getId()).orElseThrow().getStatus());
        assertTrue(notificationRepository.findByUserIdOrderBySentAtDesc(customer.getId()).size() > notifBefore);
    }

    @Test
    void adminCreatesPromotionAndExecutesUndoableCommands() throws Exception {
        String promoJson = """
                {
                  "code": "PHASE7SALE",
                  "type": "FIXED",
                  "promoValue": 1500000,
                  "validFrom": "2026-01-01",
                  "validTo": "2027-12-31",
                  "active": true
                }
                """;
        mockMvc.perform(post("/api/v1/admin/promotions")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(promoJson))
                .andExpect(status().isCreated());
        assertTrue(promotionRepository.findByCodeIgnoreCase("PHASE7SALE").isPresent());

        VehicleVariant variant = variantRepository.findBySku("HND-WAV-RED").orElseThrow();
        Vehicle vehicle = variant.getVehicle();
        BigDecimal originalPrice = vehicle.getBasePrice();
        int originalStock = variant.getStockQty();

        mockMvc.perform(patch("/api/v1/admin/stock/vehicles/" + vehicle.getId() + "/price")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"basePrice\": 25500000}"))
                .andExpect(status().isOk());
        assertEquals(0, new BigDecimal("25500000").compareTo(vehicleRepository.findById(vehicle.getId()).orElseThrow().getBasePrice()));

        mockMvc.perform(patch("/api/v1/admin/stock/variants/" + variant.getId())
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stockQty\": 25}"))
                .andExpect(status().isOk());
        assertEquals(25, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());

        List<AdminActionLog> logs = actionLogRepository.findAllByOrderByExecutedAtDescIdDesc();
        assertTrue(logs.size() >= 2);

        mockMvc.perform(post("/api/v1/admin/action-logs/undo").with(user("admin@motoshop.vn").roles("ADMIN")))
                .andExpect(status().isOk());
        assertEquals(originalStock, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());

        mockMvc.perform(post("/api/v1/admin/action-logs/undo").with(user("admin@motoshop.vn").roles("ADMIN")))
                .andExpect(status().isOk());
        assertEquals(0, originalPrice.compareTo(vehicleRepository.findById(vehicle.getId()).orElseThrow().getBasePrice()));
    }

    @Test
    void adminManagesCategoriesAndUsersWithCursorPagination() throws Exception {
        long beforeCount = categoryRepository.count();
        mockMvc.perform(post("/api/v1/admin/categories")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Xe thể thao demo\"}"))
                .andExpect(status().isCreated());
        assertEquals(beforeCount + 1, categoryRepository.count());

        User customer = userRepository.findByEmail("binh.tran@motoshop.vn").orElseThrow();
        mockMvc.perform(get("/api/v1/admin/users").with(user("admin@motoshop.vn").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(4));

        mockMvc.perform(patch("/api/v1/admin/users/" + customer.getId() + "/role")
                        .with(user("admin@motoshop.vn").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"STAFF\"}"))
                .andExpect(status().isOk());
        assertEquals(Role.STAFF, userRepository.findById(customer.getId()).orElseThrow().getRole());

        mockMvc.perform(patch("/api/v1/admin/users/" + customer.getId() + "/toggle-enabled")
                        .with(user("admin@motoshop.vn").roles("ADMIN")))
                .andExpect(status().isOk());
        assertFalse(userRepository.findById(customer.getId()).orElseThrow().isEnabled());
    }
}
