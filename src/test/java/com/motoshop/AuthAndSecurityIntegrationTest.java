package com.motoshop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.motoshop.model.enums.Role;
import com.motoshop.repository.BrandRepository;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu JWT authentication, RBAC 4 vai tro, Rate Limiting (429), an loi 500 va Actuator.
 */
@SpringBootTest(properties = {
        "motoshop.rate-limit.auth-max-requests=5",
        "motoshop.rate-limit.auth-window-seconds=60"
})
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class AuthAndSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private BrandRepository brandRepository;
    @Autowired
    private VehicleRepository vehicleRepository;
    @Autowired
    private VehicleVariantRepository vehicleVariantRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    void flywaySeedDataLoadedCorrectly() {
        assertEquals(4, brandRepository.count());
        assertEquals(14, vehicleRepository.count());
        assertTrue(vehicleVariantRepository.count() >= 28);
        assertEquals(Role.ADMIN, userRepository.findByEmail("admin@motoshop.vn").orElseThrow().getRole());
        assertEquals(Role.STAFF, userRepository.findByEmail("staff@motoshop.vn").orElseThrow().getRole());
    }

    @Test
    void guestCanAccessPublicApiButGets401OnProtectedRoutes() throws Exception {
        mockMvc.perform(get("/api/v1/home")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/vehicles")).andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));

        mockMvc.perform(get("/api/v1/admin/dashboard"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jwtLoginAndRbacEnforcesCustomerStaffAdminBoundaries() throws Exception {
        String customerToken = loginAndGetToken("an.nguyen@motoshop.vn", "123456", "10.0.0.1");
        String staffToken = loginAndGetToken("staff@motoshop.vn", "staff123", "10.0.0.2");
        String adminToken = loginAndGetToken("admin@motoshop.vn", "admin123", "10.0.0.3");

        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("an.nguyen@motoshop.vn"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(get("/api/v1/admin/orders").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/orders").header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/vehicles").header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/vehicles").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/actuator/metrics").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void registerEnforcesStrongPasswordAndAllowsLogin() throws Exception {
        String weakBody = """
                {"fullName":"Weak User","email":"weak@motoshop.vn","phone":"0909123456","password":"123","confirmPassword":"123"}
                """;
        mockMvc.perform(post("/api/v1/auth/register")
                        .header("X-Forwarded-For", "10.0.0.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weakBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        String validBody = """
                {"fullName":"Lê Văn Mới","email":"moi.le@motoshop.vn","phone":"0909123456","password":"MatKhau123","confirmPassword":"MatKhau123"}
                """;
        mockMvc.perform(post("/api/v1/auth/register")
                        .header("X-Forwarded-For", "10.0.0.11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.role").value("CUSTOMER"));

        assertTrue(userRepository.existsByEmail("moi.le@motoshop.vn"));
    }

    @Test
    void rateLimiterBlocksExcessiveAuthRequestsWith429() throws Exception {
        String badLogin = """
                {"email":"admin@motoshop.vn","password":"wrong"}
                """;
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .header("X-Forwarded-For", "192.168.99.99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(badLogin))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/api/v1/auth/login")
                        .header("X-Forwarded-For", "192.168.99.99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badLogin))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.error").value("TOO_MANY_REQUESTS"));
    }

    @Test
    void unexpectedErrorsHideInternalDetailsWithTraceId() throws Exception {
        String adminToken = loginAndGetToken("admin@motoshop.vn", "admin123", "10.0.0.50");
        mockMvc.perform(get("/api/v1/vehicles/non-numeric-id")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.traceId").isNotEmpty())
                .andExpect(jsonPath("$.message", not(containsString("NumberFormatException"))));
    }

    private String loginAndGetToken(String email, String password, String ip) throws Exception {
        String payload = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .header("X-Forwarded-For", ip)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        return root.get("accessToken").asText();
    }
}
