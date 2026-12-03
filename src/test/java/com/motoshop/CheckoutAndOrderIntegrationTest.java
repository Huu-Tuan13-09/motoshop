package com.motoshop;

import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.VehicleVariantRepository;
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

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu tich hop luong Gio hang -> Checkout (CheckoutFacade) -> Theo doi don -> Huy don.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class CheckoutAndOrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehicleVariantRepository variantRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void guestRedirectedToLoginWhenAccessingCartOrCheckout() throws Exception {
        mockMvc.perform(get("/cart"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/checkout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "an.nguyen@motoshop.vn", roles = "CUSTOMER")
    void customerCanAddToCartCheckoutViewOrderAndCancelPendingOrder() throws Exception {
        VehicleVariant variant = variantRepository.findBySku("HND-WAV-RED").orElseThrow();
        int initialStock = variant.getStockQty();
        MockHttpSession session = new MockHttpSession();

        // 1. Them xe vao gio hang
        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .with(csrf())
                        .param("variantId", String.valueOf(variant.getId()))
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        mockMvc.perform(get("/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Honda Wave Alpha 110")));

        // 2. Mo trang checkout
        mockMvc.perform(get("/checkout").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Xác nhận đặt xe")));

        // 3. Dat hang qua CheckoutFacade
        MvcResult checkoutResult = mockMvc.perform(post("/checkout")
                        .session(session)
                        .with(csrf())
                        .param("province", "HA_NOI")
                        .param("promotionCode", "TET2026")
                        .param("payFull", "false")
                        .param("paymentMethod", "VNPAY"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String redirectUrl = checkoutResult.getResponse().getRedirectedUrl();
        assertNotNull(redirectUrl);
        assertTrue(redirectUrl.matches("/orders/\\d+"));
        Long orderId = Long.parseLong(redirectUrl.substring("/orders/".length()));

        // Gio hang da duoc xoa sau khi dat thanh cong
        mockMvc.perform(get("/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Giỏ hàng hiện đang trống")));

        // Ton kho giam 1
        assertEquals(initialStock - 1, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());

        // 4. Xem chi tiet & lich su don hang
        mockMvc.perform(get("/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chờ xác nhận")))
                .andExpect(content().string(containsString("VNP-")));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("#" + orderId)));

        // Khach khac khong xem duoc don cua An
        mockMvc.perform(get("/orders/" + orderId)
                        .with(user("binh.tran@motoshop.vn").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        // 5. Khach huy don khi PENDING -> ton kho duoc hoan tra
        mockMvc.perform(post("/orders/" + orderId + "/cancel").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/" + orderId));

        Order cancelled = orderRepository.findById(orderId).orElseThrow();
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        assertEquals(initialStock, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());

        // Huy lan nua khi da CANCELLED -> bao loi chuyen trang thai
        mockMvc.perform(post("/orders/" + orderId + "/cancel").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("orderError"));
    }

    @Test
    @WithMockUser(username = "an.nguyen@motoshop.vn", roles = "CUSTOMER")
    void checkoutShowsValidationErrorWhenPromotionIsExpired() throws Exception {
        VehicleVariant variant = variantRepository.findBySku("HND-WAV-WHT").orElseThrow();
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .with(csrf())
                        .param("variantId", String.valueOf(variant.getId()))
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/checkout")
                        .session(session)
                        .with(csrf())
                        .param("province", "HA_NOI")
                        .param("promotionCode", "EXPIRED2024")
                        .param("payFull", "false")
                        .param("paymentMethod", "MOMO"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("EXPIRED2024")));
    }
}
