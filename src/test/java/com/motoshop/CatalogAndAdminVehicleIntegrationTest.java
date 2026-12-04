package com.motoshop;

import com.motoshop.model.entity.Brand;
import com.motoshop.model.entity.Category;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.Scooter;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.pattern.structural.proxy.CachedVehicleCatalogProxy;
import com.motoshop.repository.BrandRepository;
import com.motoshop.repository.CategoryRepository;
import com.motoshop.repository.VehicleRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu tich hop cho Giai doan 3: Catalog, loc/tim kiem, chi tiet, so sanh, Admin CRUD & 4 pattern.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class CatalogAndAdminVehicleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CachedVehicleCatalogProxy catalogProxy;

    @BeforeEach
    @AfterEach
    void clearProxyCache() {
        catalogProxy.evictAll();
    }

    @Test
    void guestCanBrowseCatalogFilterAndViewDetail() throws Exception {
        mockMvc.perform(get("/vehicles"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Danh mục xe máy")))
                .andExpect(content().string(containsString("Tất cả xe")));

        // Loc theo loai xe ga
        mockMvc.perform(get("/vehicles").param("vehicleType", "SCOOTER"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Honda SH 160i ABS")));

        // Loc theo danh muc cha "Xe số" -> gom tat ca xe so
        Category xeSoCategory = categoryRepository.findByParentIsNull().stream()
                .filter(c -> "Xe số".equals(c.getName()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(get("/vehicles").param("categoryId", String.valueOf(xeSoCategory.getId())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Honda Wave Alpha 110")));

        Vehicle firstVehicle = vehicleRepository.findByStatus(VehicleStatus.ACTIVE).get(0);
        mockMvc.perform(get("/vehicles/" + firstVehicle.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(firstVehicle.getName())));

        mockMvc.perform(get("/vehicles/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void guestCanCompareUpToThreeVehicles() throws Exception {
        List<Vehicle> active = vehicleRepository.findByStatus(VehicleStatus.ACTIVE);
        assertTrue(active.size() >= 4);

        MockHttpSession session = new MockHttpSession();
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/compare/add/" + active.get(i).getId())
                            .session(session)
                            .with(csrf()))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/compare"));
        }

        // Xe thu 4 bi tu choi voi thong bao canh bao
        mockMvc.perform(post("/compare/add/" + active.get(3).getId())
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("compareError"));

        mockMvc.perform(get("/compare").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(active.get(0).getName())))
                .andExpect(content().string(containsString(active.get(2).getName())));
    }

    @Test
    @WithMockUser(username = "staff@motoshop.vn", roles = "STAFF")
    void staffCannotAccessAdminVehiclesCrud() throws Exception {
        mockMvc.perform(get("/admin/vehicles"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@motoshop.vn", roles = "ADMIN")
    void adminCanCreateUsingFactoryCloneUsingPrototypeAndRefreshProxyCache() throws Exception {
        Brand honda = brandRepository.findByNameIgnoreCase("Honda").orElseThrow();
        Category leafCategory = categoryRepository.findAll().stream()
                .filter(c -> c.getChildren().isEmpty())
                .findFirst()
                .orElseThrow();

        // Nap cache truoc khi admin them xe moi
        mockMvc.perform(get("/vehicles").param("keyword", "FutureTest2026"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không tìm thấy mẫu xe nào")));

        // Admin tao xe so moi qua Factory Method
        mockMvc.perform(post("/admin/vehicles")
                        .with(csrf())
                        .param("name", "Honda FutureTest2026")
                        .param("vehicleType", "MOTORBIKE")
                        .param("brandId", String.valueOf(honda.getId()))
                        .param("categoryId", String.valueOf(leafCategory.getId()))
                        .param("basePrice", "33000000")
                        .param("engineCc", "125")
                        .param("gearCount", "4")
                        .param("clutchType", "Ly hợp tự động")
                        .param("status", "ACTIVE")
                        .param("initialColorName", "Xanh Bạc")
                        .param("initialStockQty", "6"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/vehicles"));

        // Proxy cache da duoc lam moi -> tim thay xe moi ngay
        mockMvc.perform(get("/vehicles").param("keyword", "FutureTest2026"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Honda FutureTest2026")));

        Vehicle created = vehicleRepository.findAll().stream()
                .filter(v -> "Honda FutureTest2026".equals(v.getName()))
                .findFirst()
                .orElseThrow();
        assertInstanceOf(Motorbike.class, created);

        // Admin tao xe ga moi qua Factory Method
        mockMvc.perform(post("/admin/vehicles")
                        .with(csrf())
                        .param("name", "Honda LeadTest2026")
                        .param("vehicleType", "SCOOTER")
                        .param("brandId", String.valueOf(honda.getId()))
                        .param("categoryId", String.valueOf(leafCategory.getId()))
                        .param("basePrice", "41000000")
                        .param("engineCc", "125")
                        .param("trunkCapacity", "37.0")
                        .param("smartKey", "true")
                        .param("status", "ACTIVE")
                        .param("initialColorName", "Trắng")
                        .param("initialStockQty", "4"))
                .andExpect(status().is3xxRedirection());

        Vehicle createdScooter = vehicleRepository.findAll().stream()
                .filter(v -> "Honda LeadTest2026".equals(v.getName()))
                .findFirst()
                .orElseThrow();
        assertInstanceOf(Scooter.class, createdScooter);
        assertEquals(37.0, ((Scooter) createdScooter).getTrunkCapacity());

        // Admin nhan ban xe qua Prototype
        MvcResult cloneResult = mockMvc.perform(post("/admin/vehicles/" + created.getId() + "/clone")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String redirectUrl = cloneResult.getResponse().getRedirectedUrl();
        assertNotNull(redirectUrl);
        assertTrue(redirectUrl.matches("/admin/vehicles/\\d+/edit"));

        Vehicle cloned = vehicleRepository.findAll().stream()
                .filter(v -> "Honda FutureTest2026 (bản sao)".equals(v.getName()))
                .findFirst()
                .orElseThrow();
        assertEquals(VehicleStatus.DRAFT, cloned.getStatus());
        assertEquals(1, cloned.getVariants().size());
    }

    @Test
    void seededVehiclesServeRealImagesFromStaticAndImageDirectory() throws Exception {
        List<Vehicle> active = vehicleRepository.findByStatus(VehicleStatus.ACTIVE);
        assertEquals(14, active.size());
        for (Vehicle v : active) {
            assertNotNull(v.getImageUrl());
            assertTrue(v.getImageUrl().startsWith("/img/vehicles/"),
                    "Expected real vehicle image for " + v.getName() + " but got " + v.getImageUrl());
            mockMvc.perform(get(v.getImageUrl())).andExpect(status().isOk());
        }
        mockMvc.perform(get("/image/Honda_Wave_Alpha_110.png")).andExpect(status().isOk());
        mockMvc.perform(get("/vehicles"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/img/vehicles/")));
    }
}
