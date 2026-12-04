package com.motoshop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import jakarta.servlet.http.Cookie;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu tich hop Catalog Cursor Pagination, Composite, Factory Method, Prototype, Proxy va Soft-Delete.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class CatalogAndAdminVehicleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private VehicleRepository vehicleRepository;
    @Autowired
    private BrandRepository brandRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private CachedVehicleCatalogProxy catalogProxy;
    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    @AfterEach
    void clearProxyCache() {
        catalogProxy.evictAll();
    }

    @Test
    void guestCanBrowseCatalogWithCursorPaginationAndFilters() throws Exception {
        MvcResult firstPage = mockMvc.perform(get("/api/v1/vehicles").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(5))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.nextCursor").isNumber())
                .andReturn();

        Long nextCursor = objectMapper.readTree(firstPage.getResponse().getContentAsString())
                .get("nextCursor").asLong();

        mockMvc.perform(get("/api/v1/vehicles")
                        .param("cursor", String.valueOf(nextCursor))
                        .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(5))
                .andExpect(jsonPath("$.hasNext").value(true));

        mockMvc.perform(get("/api/v1/vehicles/filters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryTree.name").value("Tất cả xe"))
                .andExpect(jsonPath("$.brands.length()").value(4));

        Vehicle firstVehicle = vehicleRepository.findByStatus(VehicleStatus.ACTIVE).get(0);
        mockMvc.perform(get("/api/v1/vehicles/" + firstVehicle.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(firstVehicle.getName()));

        mockMvc.perform(get("/api/v1/vehicles/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void guestCanCompareUpToThreeVehiclesViaSpringSession() throws Exception {
        List<Vehicle> active = vehicleRepository.findByStatus(VehicleStatus.ACTIVE);
        assertTrue(active.size() >= 4);

        Cookie sessionCookie = null;
        for (int i = 0; i < 3; i++) {
            var req = post("/api/v1/compare/" + active.get(i).getId());
            if (sessionCookie != null) {
                req.cookie(sessionCookie);
            }
            MvcResult res = mockMvc.perform(req).andExpect(status().isOk()).andReturn();
            if (sessionCookie == null) {
                sessionCookie = res.getResponse().getCookie("SESSION");
                assertNotNull(sessionCookie);
            }
        }

        mockMvc.perform(post("/api/v1/compare/" + active.get(3).getId()).cookie(sessionCookie))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/compare").cookie(sessionCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicles.length()").value(3));
    }

    @Test
    @WithMockUser(username = "admin@motoshop.vn", roles = "ADMIN")
    void adminCreatesFactoryClonesPrototypeSoftDeletesAndRefreshesProxy() throws Exception {
        Brand honda = brandRepository.findByNameIgnoreCase("Honda").orElseThrow();
        Category leafCategory = categoryRepository.findAll().stream()
                .filter(c -> c.getChildren().isEmpty())
                .findFirst()
                .orElseThrow();

        String motorbikeJson = String.format("""
                {
                  "name": "Honda FutureTest2026",
                  "vehicleType": "MOTORBIKE",
                  "brandId": %d,
                  "categoryId": %d,
                  "basePrice": 33000000,
                  "engineCc": 125,
                  "gearCount": 4,
                  "clutchType": "Ly hợp tự động",
                  "status": "ACTIVE",
                  "initialColorName": "Xanh Bạc",
                  "initialStockQty": 6
                }
                """, honda.getId(), leafCategory.getId());

        MvcResult createRes = mockMvc.perform(post("/api/v1/admin/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(motorbikeJson))
                .andExpect(status().isCreated())
                .andReturn();
        Long createdId = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        Vehicle created = vehicleRepository.findById(createdId).orElseThrow();
        assertInstanceOf(Motorbike.class, created);

        // Cache refreshed -> search finds it
        mockMvc.perform(get("/api/v1/vehicles").param("keyword", "FutureTest2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].name").value("Honda FutureTest2026"));

        // Prototype clone
        MvcResult cloneRes = mockMvc.perform(post("/api/v1/admin/vehicles/" + createdId + "/clone"))
                .andExpect(status().isCreated())
                .andReturn();
        Long clonedId = objectMapper.readTree(cloneRes.getResponse().getContentAsString()).get("id").asLong();
        Vehicle cloned = vehicleRepository.findById(clonedId).orElseThrow();
        assertEquals(VehicleStatus.DRAFT, cloned.getStatus());

        // Create Scooter via Factory Method
        String scooterJson = String.format("""
                {
                  "name": "Honda LeadTest2026",
                  "vehicleType": "SCOOTER",
                  "brandId": %d,
                  "categoryId": %d,
                  "basePrice": 41000000,
                  "engineCc": 125,
                  "trunkCapacity": 37.0,
                  "smartKey": true,
                  "status": "ACTIVE",
                  "initialColorName": "Trắng",
                  "initialStockQty": 4
                }
                """, honda.getId(), leafCategory.getId());
        MvcResult scooterRes = mockMvc.perform(post("/api/v1/admin/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scooterJson))
                .andExpect(status().isCreated())
                .andReturn();
        Long scooterId = objectMapper.readTree(scooterRes.getResponse().getContentAsString()).get("id").asLong();
        assertInstanceOf(Scooter.class, vehicleRepository.findById(scooterId).orElseThrow());

        // Soft delete hides from active queries via @SQLRestriction
        mockMvc.perform(delete("/api/v1/admin/vehicles/" + createdId))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();
        assertTrue(vehicleRepository.findById(createdId).isEmpty());
    }

    @Test
    void seededVehiclesServeRealImages() throws Exception {
        List<Vehicle> active = vehicleRepository.findByStatus(VehicleStatus.ACTIVE);
        assertEquals(14, active.size());
        for (Vehicle v : active) {
            assertNotNull(v.getImageUrl());
            mockMvc.perform(get(v.getImageUrl())).andExpect(status().isOk());
        }
    }
}
