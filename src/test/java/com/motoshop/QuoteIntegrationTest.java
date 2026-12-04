package com.motoshop;

import com.motoshop.model.entity.Accessory;
import com.motoshop.model.entity.InsurancePackage;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.repository.AccessoryRepository;
import com.motoshop.repository.InsurancePackageRepository;
import com.motoshop.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu tich hop REST API tinh gia lan banh (Decorator) va tra gop (Strategy) tai /api/v1/quote.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class QuoteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private VehicleRepository vehicleRepository;
    @Autowired
    private AccessoryRepository accessoryRepository;
    @Autowired
    private InsurancePackageRepository insurancePackageRepository;

    @Test
    void guestCanLoadDefaultQuoteOptionsAndResult() throws Exception {
        mockMvc.perform(get("/api/v1/quote"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.options.vehicles.length()").value(14))
                .andExpect(jsonPath("$.result.rollingPrice").isNumber())
                .andExpect(jsonPath("$.result.installmentPlan.schedule.length()").value(12));
    }

    @Test
    void postQuoteComputesHandVerifiedRollingPriceAndFlatRateSchedule() throws Exception {
        Vehicle winnerX = vehicleRepository.findAll().stream()
                .filter(v -> "Honda Winner X 150".equals(v.getName()))
                .findFirst()
                .orElseThrow();
        VehicleVariant redVariant = winnerX.getVariants().stream()
                .filter(vv -> "Đỏ Đen HRC".equals(vv.getColorName()))
                .findFirst()
                .orElseThrow();
        Accessory helmet = accessoryRepository.findAll().stream()
                .filter(a -> a.getName().contains("Mũ bảo hiểm"))
                .findFirst()
                .orElseThrow();
        InsurancePackage tnds = insurancePackageRepository.findAll().stream()
                .filter(i -> i.getName().contains("TNDS"))
                .findFirst()
                .orElseThrow();

        String body = String.format("""
                {
                  "vehicleId": %d,
                  "variantId": %d,
                  "province": "HA_NOI",
                  "accessoryIds": [%d],
                  "insuranceId": %d,
                  "promotionCode": "TET2026",
                  "downPaymentPercent": 20,
                  "installmentMonths": 12,
                  "installmentType": "FLAT_RATE",
                  "annualRatePercent": 12.0
                }
                """, winnerX.getId(), redVariant.getId(), helmet.getId(), tnds.getId());

        mockMvc.perform(post("/api/v1/quote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rollingPrice").value(47916000))
                .andExpect(jsonPath("$.downPaymentAmount").value(9583200))
                .andExpect(jsonPath("$.loanPrincipal").value(38332800))
                .andExpect(jsonPath("$.installmentPlan.totalInterest").value(4599936))
                .andExpect(jsonPath("$.installmentPlan.totalPayment").value(42932736));
    }

    @Test
    void expiredPromotionReturnsWarningWithoutFailing() throws Exception {
        Vehicle wave = vehicleRepository.findAll().stream()
                .filter(v -> "Honda Wave Alpha 110".equals(v.getName()))
                .findFirst()
                .orElseThrow();

        String body = String.format("""
                {
                  "vehicleId": %d,
                  "province": "DA_NANG",
                  "promotionCode": "EXPIRED2024",
                  "downPaymentPercent": 30,
                  "installmentMonths": 12,
                  "installmentType": "ZERO_INTEREST",
                  "annualRatePercent": 8.5
                }
                """, wave.getId());

        mockMvc.perform(post("/api/v1/quote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promotionWarning", containsString("EXPIRED2024")))
                .andExpect(jsonPath("$.installmentPlan.totalInterest").value(0));
    }
}
