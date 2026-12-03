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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu tich hop trang tinh gia lan banh (Decorator) va tra gop (Strategy) tai /quote.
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
    void guestCanLoadDefaultQuotePage() throws Exception {
        mockMvc.perform(get("/quote"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tính giá lăn bánh &amp; Trả góp")))
                .andExpect(content().string(containsString("Bảng chi tiết giá lăn bánh (Decorator)")))
                .andExpect(content().string(containsString("Kế hoạch trả góp từng kỳ (Strategy)")))
                .andExpect(content().string(containsString("Kỳ 12")));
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

        // Tinh tay:
        // Base = 46.000.000, HA_NOI 5% = 2.300.000, Helmet = 550.000, TNDS = 66.000, TET2026 = -1.000.000
        // Gia lan banh = 47.916.000
        // Tra truoc 20% = 9.583.200 -> Vay P = 38.332.800
        // Lai phang 12%/nam x 12 thang -> Tong lai = 4.599.936 -> Tong tra = 42.932.736
        mockMvc.perform(post("/quote")
                        .with(csrf())
                        .param("vehicleId", String.valueOf(winnerX.getId()))
                        .param("variantId", String.valueOf(redVariant.getId()))
                        .param("province", "HA_NOI")
                        .param("accessoryIds", String.valueOf(helmet.getId()))
                        .param("insuranceId", String.valueOf(tnds.getId()))
                        .param("promotionCode", "TET2026")
                        .param("downPaymentPercent", "20")
                        .param("installmentMonths", "12")
                        .param("installmentType", "FLAT_RATE")
                        .param("annualRatePercent", "12.0"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("47.916.000")))
                .andExpect(content().string(containsString("9.583.200")))
                .andExpect(content().string(containsString("38.332.800")))
                .andExpect(content().string(containsString("4.599.936")))
                .andExpect(content().string(containsString("42.932.736")))
                .andExpect(content().string(containsString("Kỳ 12")));
    }

    @Test
    void expiredPromotionShowsWarningAndDoesNotFail() throws Exception {
        Vehicle wave = vehicleRepository.findAll().stream()
                .filter(v -> "Honda Wave Alpha 110".equals(v.getName()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(post("/quote")
                        .with(csrf())
                        .param("vehicleId", String.valueOf(wave.getId()))
                        .param("province", "DA_NANG")
                        .param("promotionCode", "EXPIRED2024")
                        .param("downPaymentPercent", "30")
                        .param("installmentMonths", "12")
                        .param("installmentType", "ZERO_INTEREST")
                        .param("annualRatePercent", "8.5"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("EXPIRED2024")))
                .andExpect(content().string(containsString("Ưu đãi 0% lãi suất")));
    }
}
