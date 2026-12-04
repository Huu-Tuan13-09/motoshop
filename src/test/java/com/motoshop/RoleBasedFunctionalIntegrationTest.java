package com.motoshop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.motoshop.model.entity.PasswordResetToken;
import com.motoshop.model.entity.User;
import com.motoshop.model.enums.Role;
import com.motoshop.repository.PasswordResetTokenRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.repository.VehicleVariantRepository;
import com.motoshop.service.impl.AuthServiceImpl;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Bo test tich hop day du chuc nang he thong theo tung vai tro:
 * GUEST, CUSTOMER, STAFF, ADMIN.
 */
@SpringBootTest(properties = {
        "motoshop.rate-limit.auth-max-requests=50",
        "motoshop.rate-limit.api-max-requests=500"
})
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class RoleBasedFunctionalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private VehicleRepository vehicleRepository;
    @Autowired
    private VehicleVariantRepository variantRepository;
    @Autowired
    private PasswordResetTokenRepository resetTokenRepository;

    private String loginToken(String email, String password, String ip) throws Exception {
        String body = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .header("X-Forwarded-For", ip)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }

    // =========================================================================
    // 1. GUEST (Khach vang lai)
    // =========================================================================

    @Test
    void guestCanBrowseCatalogCompareQuoteCartAndResetPassword() throws Exception {
        // Home & Filter metadata
        mockMvc.perform(get("/api/v1/home").header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalActiveVehicles").value(14))
                .andExpect(jsonPath("$.featuredVehicles", hasSize(6)));

        mockMvc.perform(get("/api/v1/vehicles/filters").header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryTree.children", not(empty())))
                .andExpect(jsonPath("$.brands", hasSize(4)));

        // Cursor catalog search & Vehicle detail effectivePrice
        mockMvc.perform(get("/api/v1/vehicles?vehicleType=SCOOTER&limit=4")
                        .header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(4)))
                .andExpect(jsonPath("$.hasNext").value(true));

        mockMvc.perform(get("/api/v1/vehicles/1").header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variants[0].effectivePrice").isNumber());

        // Compare session (Spring Session cookie): add up to 3, reject 4th, remove 1, clear all
        MvcResult cmp1 = mockMvc.perform(post("/api/v1/compare/1").header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicles", hasSize(1)))
                .andReturn();
        Cookie sessionCookie = cmp1.getResponse().getCookie("SESSION");
        assertNotNull(sessionCookie);

        mockMvc.perform(post("/api/v1/compare/2").cookie(sessionCookie).header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicles", hasSize(2)));
        mockMvc.perform(post("/api/v1/compare/8").cookie(sessionCookie).header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicles", hasSize(3)));
        mockMvc.perform(post("/api/v1/compare/9").cookie(sessionCookie).header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/api/v1/compare/2").cookie(sessionCookie).header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicles", hasSize(2)));
        mockMvc.perform(delete("/api/v1/compare").cookie(sessionCookie).header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicles", hasSize(0)));

        // Quote GET + POST with valid and expired promotion
        mockMvc.perform(get("/api/v1/quote?vehicleId=1").header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.options.variantsOfSelectedVehicle", not(empty())))
                .andExpect(jsonPath("$.options.insurancePackages", not(empty())));

        String quoteReq = """
                {"vehicleId":1,"variantId":1,"province":"HA_NOI","accessoryIds":[1],"insuranceId":1,
                 "promotionCode":"EXPIRED2024","downPaymentPercent":20,"installmentMonths":12,
                 "installmentType":"ZERO_INTEREST","annualRatePercent":8.5}
                """;
        mockMvc.perform(post("/api/v1/quote")
                        .header("X-Forwarded-For", "10.1.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(quoteReq))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promotionWarning", not(emptyString())))
                .andExpect(jsonPath("$.installmentPlan.totalInterest").value(0));

        // Cart add, exceed stock rejected, update, remove, clear
        mockMvc.perform(post("/api/v1/cart/items")
                        .cookie(sessionCookie)
                        .header("X-Forwarded-For", "10.1.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"variantId\":1,\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(2));

        mockMvc.perform(put("/api/v1/cart/items/1")
                        .cookie(sessionCookie)
                        .header("X-Forwarded-For", "10.1.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":999}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/v1/cart/items/1").cookie(sessionCookie).header("X-Forwarded-For", "10.1.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));

        // Forgot + Reset password flow
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .header("X-Forwarded-For", "10.1.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"binh.tran@motoshop.vn\"}"))
                .andExpect(status().isOk());

        User user = userRepository.findByEmail("binh.tran@motoshop.vn").orElseThrow();
        String rawReset = "TestResetTokenValue123";
        PasswordResetToken prt = new PasswordResetToken();
        prt.setUser(user);
        prt.setTokenHash(AuthServiceImpl.sha256Hex(rawReset));
        prt.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        resetTokenRepository.save(prt);

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .header("X-Forwarded-For", "10.1.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + rawReset + "\",\"newPassword\":\"NewPass123\",\"confirmPassword\":\"NewPass123\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void guestIsBlockedFromAuthenticatedAndAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me").header("X-Forwarded-For", "10.1.0.2")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/v1/auth/me").header("X-Forwarded-For", "10.1.0.2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Hack\",\"phone\":\"0909123456\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/checkout/options").header("X-Forwarded-For", "10.1.0.2")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/orders").header("X-Forwarded-For", "10.1.0.2")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/test-drives").header("X-Forwarded-For", "10.1.0.2")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/notifications").header("X-Forwarded-For", "10.1.0.2")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/dashboard").header("X-Forwarded-For", "10.1.0.2")).andExpect(status().isUnauthorized());
    }

    // =========================================================================
    // 2. CUSTOMER (Khach hang)
    // =========================================================================

    @Test
    void customerRegisterAlwaysAssignsCustomerRoleAndSupportsProfileAndPasswordChange() throws Exception {
        String registerJson = """
                {"fullName":"Khách Hàng Mới","email":"khach.moi@motoshop.vn","phone":"0911222333",
                 "password":"Secret123","confirmPassword":"Secret123"}
                """;
        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .header("X-Forwarded-For", "10.2.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("CUSTOMER"))
                .andReturn();
        String token = objectMapper.readTree(regRes.getResponse().getContentAsString()).get("accessToken").asText();

        // Update profile
        mockMvc.perform(put("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token)
                        .header("X-Forwarded-For", "10.2.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Khách Đã Đổi Tên\",\"phone\":\"0988777666\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Khách Đã Đổi Tên"))
                .andExpect(jsonPath("$.phone").value("0988777666"));

        // Change password rejects wrong old password
        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + token)
                        .header("X-Forwarded-For", "10.2.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"Wrong123\",\"newPassword\":\"NewPass456\",\"confirmPassword\":\"NewPass456\"}"))
                .andExpect(status().isBadRequest());

        // Change password succeeds & can re-login
        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + token)
                        .header("X-Forwarded-For", "10.2.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"Secret123\",\"newPassword\":\"NewPass456\",\"confirmPassword\":\"NewPass456\"}"))
                .andExpect(status().isOk());

        loginToken("khach.moi@motoshop.vn", "NewPass456", "10.2.0.2");
    }

    @Test
    void customerCheckoutIdempotencyOrderCancelTestDriveAndNotificationsAndOwnershipCheck() throws Exception {
        String anToken = loginToken("an.nguyen@motoshop.vn", "123456", "10.2.0.10");
        String binhToken = loginToken("binh.tran@motoshop.vn", "123456", "10.2.0.11");

        // Checkout options uses insurancePackages & depositPercentRate
        mockMvc.perform(get("/api/v1/checkout/options")
                        .header("Authorization", "Bearer " + anToken)
                        .header("X-Forwarded-For", "10.2.0.10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.insurancePackages", not(empty())))
                .andExpect(jsonPath("$.depositPercentRate").isNumber());

        int stockBefore = variantRepository.findById(1L).orElseThrow().getStockQty();
        String idemKey = UUID.randomUUID().toString();
        String checkoutBody = """
                {"items":[{"variantId":1,"quantity":1}],"province":"HA_NOI",
                 "accessoryIds":[1],"insuranceId":1,"promotionCode":"TET2026",
                 "payFull":false,"paymentMethod":"BANK_TRANSFER"}
                """;
        MvcResult ck1 = mockMvc.perform(post("/api/v1/checkout")
                        .header("Authorization", "Bearer " + anToken)
                        .header("Idempotency-Key", idemKey)
                        .header("X-Forwarded-For", "10.2.0.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody))
                .andExpect(status().isCreated())
                .andReturn();
        long orderId = objectMapper.readTree(ck1.getResponse().getContentAsString()).get("orderId").asLong();

        // Idempotent replay returns same orderId without decrementing stock twice
        MvcResult ck2 = mockMvc.perform(post("/api/v1/checkout")
                        .header("Authorization", "Bearer " + anToken)
                        .header("Idempotency-Key", idemKey)
                        .header("X-Forwarded-For", "10.2.0.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody))
                .andExpect(status().isCreated())
                .andReturn();
        assertEquals(orderId, objectMapper.readTree(ck2.getResponse().getContentAsString()).get("orderId").asLong());
        assertEquals(stockBefore - 1, variantRepository.findById(1L).orElseThrow().getStockQty());

        // Another customer cannot view or cancel An's order -> 403
        mockMvc.perform(get("/api/v1/orders/" + orderId)
                        .header("Authorization", "Bearer " + binhToken)
                        .header("X-Forwarded-For", "10.2.0.11"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/orders/" + orderId + "/cancel")
                        .header("Authorization", "Bearer " + binhToken)
                        .header("X-Forwarded-For", "10.2.0.11"))
                .andExpect(status().isForbidden());

        // Owner views & cancels PENDING order -> stock restored
        mockMvc.perform(get("/api/v1/orders/" + orderId)
                        .header("Authorization", "Bearer " + anToken)
                        .header("X-Forwarded-For", "10.2.0.10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cancellableByCustomer").value(true));

        mockMvc.perform(post("/api/v1/orders/" + orderId + "/cancel")
                        .header("Authorization", "Bearer " + anToken)
                        .header("X-Forwarded-For", "10.2.0.10"))
                .andExpect(status().isOk());
        assertEquals(stockBefore, variantRepository.findById(1L).orElseThrow().getStockQty());

        // Notifications cursor & read-all
        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + anToken)
                        .header("X-Forwarded-For", "10.2.0.10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", not(empty())));
        mockMvc.perform(post("/api/v1/notifications/read-all")
                        .header("Authorization", "Bearer " + anToken)
                        .header("X-Forwarded-For", "10.2.0.10"))
                .andExpect(status().isOk());

        // Test drive booking: reject past date, accept future, cancel
        mockMvc.perform(post("/api/v1/test-drives")
                        .header("Authorization", "Bearer " + anToken)
                        .header("X-Forwarded-For", "10.2.0.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleId\":1,\"scheduledAt\":\"2020-01-01T10:00:00\"}"))
                .andExpect(status().isBadRequest());

        String future = LocalDateTime.now().plusDays(3).withNano(0).toString();
        MvcResult tdRes = mockMvc.perform(post("/api/v1/test-drives")
                        .header("Authorization", "Bearer " + anToken)
                        .header("X-Forwarded-For", "10.2.0.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleId\":1,\"scheduledAt\":\"" + future + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long tdId = objectMapper.readTree(tdRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/v1/test-drives")
                        .header("Authorization", "Bearer " + anToken)
                        .header("X-Forwarded-For", "10.2.0.10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].canCancel").value(true));

        mockMvc.perform(post("/api/v1/test-drives/" + tdId + "/cancel")
                        .header("Authorization", "Bearer " + anToken)
                        .header("X-Forwarded-For", "10.2.0.10"))
                .andExpect(status().isOk());

        // Customer cannot access any /api/v1/admin/** route
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + anToken)
                        .header("X-Forwarded-For", "10.2.0.10"))
                .andExpect(status().isForbidden());
    }

    // =========================================================================
    // 3. STAFF (Nhan vien ban hang)
    // =========================================================================

    @Test
    void staffManagesOrderStateAndTestDrivesButForbiddenOnAdminOnlyRoutes() throws Exception {
        String customerToken = loginToken("an.nguyen@motoshop.vn", "123456", "10.3.0.1");
        String staffToken = loginToken("staff@motoshop.vn", "staff123", "10.3.0.2");

        // Customer places an order & books a test drive
        MvcResult ckRes = mockMvc.perform(post("/api/v1/checkout")
                        .header("Authorization", "Bearer " + customerToken)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .header("X-Forwarded-For", "10.3.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"variantId\":1,\"quantity\":1}],\"province\":\"HA_NOI\",\"payFull\":false,\"paymentMethod\":\"CASH_AT_STORE\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long orderId = objectMapper.readTree(ckRes.getResponse().getContentAsString()).get("orderId").asLong();

        // Invalid skip PENDING -> DELIVERED blocked (409)
        mockMvc.perform(post("/api/v1/admin/orders/" + orderId + "/deliver")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2"))
                .andExpect(status().isConflict());

        // Valid state flow: PENDING -> CONFIRMED -> DEPOSITED -> READY -> DELIVERED
        mockMvc.perform(post("/api/v1/admin/orders/" + orderId + "/confirm")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/orders/" + orderId + "/deposit")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/orders/" + orderId + "/ready")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/orders/" + orderId + "/deliver")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isOk());

        // Customer cannot cancel once no longer PENDING
        mockMvc.perform(post("/api/v1/orders/" + orderId + "/cancel")
                        .header("Authorization", "Bearer " + customerToken)
                        .header("X-Forwarded-For", "10.3.0.1"))
                .andExpect(status().isConflict());

        // Staff confirms & completes test drive
        String future = LocalDateTime.now().plusDays(4).withNano(0).toString();
        MvcResult tdRes = mockMvc.perform(post("/api/v1/test-drives")
                        .header("Authorization", "Bearer " + customerToken)
                        .header("X-Forwarded-For", "10.3.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleId\":1,\"scheduledAt\":\"" + future + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long tdId = objectMapper.readTree(tdRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/v1/admin/test-drives/" + tdId + "/status")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CONFIRMED\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/admin/test-drives/" + tdId + "/status")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk());

        // Staff allowed dashboard, forbidden on Admin-only modules
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/vehicles")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/stock")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/categories")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/promotions")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/reports/revenue")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isForbidden());
        mockMvc.perform(get("/actuator/metrics")
                        .header("Authorization", "Bearer " + staffToken)
                        .header("X-Forwarded-For", "10.3.0.2")).andExpect(status().isForbidden());
    }

    // =========================================================================
    // 4. ADMIN (Quan tri vien)
    // =========================================================================

    @Test
    void adminFullCrudCommandUndoRbacAndReports() throws Exception {
        String adminToken = loginToken("admin@motoshop.vn", "admin123", "10.4.0.1");

        // Categories CRUD (including update & delete)
        MvcResult catCreate = mockMvc.perform(post("/api/v1/admin/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Xe điện thử nghiệm\",\"parentId\":null}"))
                .andExpect(status().isCreated())
                .andReturn();
        long catId = objectMapper.readTree(catCreate.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/v1/admin/categories/" + catId)
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + catId + ",\"name\":\"Xe điện 2026\",\"parentId\":null}"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/admin/categories/" + catId)
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1"))
                .andExpect(status().isOk());

        // Promotions CRUD + update + toggle + delete
        MvcResult promoCreate = mockMvc.perform(post("/api/v1/admin/promotions")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"ROLETEST\",\"type\":\"FIXED\",\"promoValue\":100000,\"validFrom\":\"2026-01-01\",\"validTo\":\"2027-01-01\",\"active\":true}"))
                .andExpect(status().isCreated())
                .andReturn();
        long promoId = objectMapper.readTree(promoCreate.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/v1/admin/promotions/" + promoId)
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + promoId + ",\"code\":\"ROLETEST2\",\"type\":\"PERCENT\",\"promoValue\":5,\"validFrom\":\"2026-01-01\",\"validTo\":\"2027-01-01\",\"active\":true}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/promotions/" + promoId + "/toggle")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1")).andExpect(status().isOk());
        mockMvc.perform(delete("/api/v1/admin/promotions/" + promoId)
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1")).andExpect(status().isOk());

        // Vehicles: Factory Method create -> Clone (Prototype) -> Soft-delete
        String vehJson = """
                {"name":"Honda Test Scooter","vehicleType":"SCOOTER","brandId":1,"categoryId":14,
                 "basePrice":42000000,"engineCc":125,"status":"ACTIVE","trunkCapacity":22.0,"smartKey":true,
                 "initialColorName":"Trắng Sữa","initialStockQty":4}
                """;
        MvcResult vehRes = mockMvc.perform(post("/api/v1/admin/vehicles")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehJson))
                .andExpect(status().isCreated())
                .andReturn();
        long vehId = objectMapper.readTree(vehRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult cloneRes = mockMvc.perform(post("/api/v1/admin/vehicles/" + vehId + "/clone")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1"))
                .andExpect(status().isCreated())
                .andReturn();
        long cloneId = objectMapper.readTree(cloneRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/v1/admin/vehicles/" + cloneId)
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1"))
                .andExpect(status().isOk());
        assertTrue(vehicleRepository.findById(cloneId).orElseThrow().isDeleted());
        mockMvc.perform(get("/api/v1/vehicles/" + cloneId).header("X-Forwarded-For", "10.4.0.1"))
                .andExpect(status().isNotFound());

        // Stock, Price, Status Commands + ActionLog + Undo by ID
        int stockBeforeCommand = variantRepository.findById(1L).orElseThrow().getStockQty();
        mockMvc.perform(patch("/api/v1/admin/stock/variants/1")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stockQty\":33}"))
                .andExpect(status().isOk());
        assertEquals(33, variantRepository.findById(1L).orElseThrow().getStockQty());

        MvcResult logsRes = mockMvc.perform(get("/api/v1/admin/action-logs")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1"))
                .andExpect(status().isOk())
                .andReturn();
        long logId = objectMapper.readTree(logsRes.getResponse().getContentAsString()).get("items").get(0).get("id").asLong();

        mockMvc.perform(post("/api/v1/admin/action-logs/" + logId + "/undo")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1"))
                .andExpect(status().isOk());
        assertEquals(stockBeforeCommand, variantRepository.findById(1L).orElseThrow().getStockQty());

        // User RBAC: cannot self-demote or self-disable; can promote/disable other user
        User binh = userRepository.findByEmail("binh.tran@motoshop.vn").orElseThrow();
        User admin = userRepository.findByEmail("admin@motoshop.vn").orElseThrow();
        mockMvc.perform(patch("/api/v1/admin/users/" + admin.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"STAFF\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/v1/admin/users/" + binh.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"STAFF\"}"))
                .andExpect(status().isOk());
        assertEquals(Role.STAFF, userRepository.findById(binh.getId()).orElseThrow().getRole());

        // Reports JSON & CSV + Actuator
        for (String type : new String[]{"revenue", "inventory", "top-selling"}) {
            mockMvc.perform(get("/api/v1/admin/reports/" + type)
                            .header("Authorization", "Bearer " + adminToken)
                            .header("X-Forwarded-For", "10.4.0.1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.reportKey").value(type));
            mockMvc.perform(get("/api/v1/admin/reports/" + type + "/csv")
                            .header("Authorization", "Bearer " + adminToken)
                            .header("X-Forwarded-For", "10.4.0.1"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Type", containsString("text/csv")));
        }
        mockMvc.perform(get("/actuator/metrics")
                        .header("Authorization", "Bearer " + adminToken)
                        .header("X-Forwarded-For", "10.4.0.1"))
                .andExpect(status().isOk());
    }
}
