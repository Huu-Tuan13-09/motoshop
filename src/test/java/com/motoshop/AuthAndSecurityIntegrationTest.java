package com.motoshop;

import com.motoshop.model.enums.Role;
import com.motoshop.repository.BrandRepository;
import com.motoshop.repository.UserRepository;
import com.motoshop.repository.VehicleRepository;
import com.motoshop.repository.VehicleVariantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu tich hop du lieu mau, dang ky/dang nhap va phan quyen 4 vai tro.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class AuthAndSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private VehicleVariantRepository vehicleVariantRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void seedDataLoadedCorrectly() {
        assertEquals(4, brandRepository.count());
        assertEquals(14, vehicleRepository.count());
        assertTrue(vehicleVariantRepository.count() >= 28);
        assertEquals(Role.ADMIN, userRepository.findByEmail("admin@motoshop.vn").orElseThrow().getRole());
        assertEquals(Role.STAFF, userRepository.findByEmail("staff@motoshop.vn").orElseThrow().getRole());
    }

    @Test
    void guestCanAccessPublicPagesButRedirectedFromProtectedRoutes() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());

        mockMvc.perform(get("/orders"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "an.nguyen@motoshop.vn", roles = "CUSTOMER")
    void customerDeniedAccessToAdminRoutes() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/admin")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/vehicles")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "staff@motoshop.vn", roles = "STAFF")
    void staffCanAccessDashboardButDeniedAdminOnlyRoutes() throws Exception {
        mockMvc.perform(get("/admin")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/vehicles")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@motoshop.vn", roles = "ADMIN")
    void adminCanAccessDashboardAndAdminRoutes() throws Exception {
        mockMvc.perform(get("/admin")).andExpect(status().isOk());
        int status = mockMvc.perform(get("/admin/vehicles")).andReturn().getResponse().getStatus();
        assertNotEquals(401, status);
        assertNotEquals(403, status);
    }

    @Test
    void seedAccountsCanAuthenticateWithFormLogin() throws Exception {
        mockMvc.perform(formLogin("/login")
                        .userParameter("email")
                        .user("admin@motoshop.vn")
                        .password("admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(formLogin("/login")
                        .userParameter("email")
                        .user("staff@motoshop.vn")
                        .password("staff123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void registerCustomerCreatesAccountAndAllowsLogin() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Lê Văn Mới")
                        .param("email", "moi.le@motoshop.vn")
                        .param("phone", "0909123456")
                        .param("password", "matkhau123")
                        .param("confirmPassword", "matkhau123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        assertTrue(userRepository.existsByEmail("moi.le@motoshop.vn"));

        mockMvc.perform(formLogin("/login")
                        .userParameter("email")
                        .user("moi.le@motoshop.vn")
                        .password("matkhau123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }
}
