package com.motoshop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentStatus;
import com.motoshop.pattern.structural.adapter.HmacUtil;
import com.motoshop.repository.OrderRepository;
import com.motoshop.repository.PaymentRepository;
import com.motoshop.repository.VehicleVariantRepository;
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

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiem thu tich hop Gio hang (Spring Session) -> Checkout (Idempotency + Atomic Lock) -> Webhook -> Order Cursor.
 */
@SpringBootTest(properties = {
        "motoshop.payment.bank.webhook-secret=BANK_TEST_SECRET_2026"
})
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class CheckoutAndOrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private VehicleVariantRepository variantRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    void guestCanUseSessionCartButNeedsAuthForCheckout() throws Exception {
        VehicleVariant variant = variantRepository.findBySku("HND-WAV-RED").orElseThrow();

        MvcResult addRes = mockMvc.perform(post("/api/v1/cart/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"variantId\":%d,\"quantity\":1}", variant.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andReturn();
        Cookie sessionCookie = addRes.getResponse().getCookie("SESSION");
        assertNotNull(sessionCookie);

        mockMvc.perform(post("/api/v1/checkout")
                        .cookie(sessionCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"province\":\"HA_NOI\",\"payFull\":false,\"paymentMethod\":\"BANK_TRANSFER\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "an.nguyen@motoshop.vn", roles = "CUSTOMER")
    void customerCheckoutBankWebhookAndCancelFlowWorkEndToEnd() throws Exception {
        VehicleVariant variant = variantRepository.findBySku("HND-WAV-RED").orElseThrow();
        int initialStock = variant.getStockQty();

        // 1. Add to Spring Session Cart
        MvcResult cartRes = mockMvc.perform(post("/api/v1/cart/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"variantId\":%d,\"quantity\":1}", variant.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].vehicleName").value("Honda Wave Alpha 110"))
                .andReturn();
        Cookie sessionCookie = cartRes.getResponse().getCookie("SESSION");
        assertNotNull(sessionCookie);

        // 2. Checkout with Idempotency-Key
        String idemKey = "api-idem-" + UUID.randomUUID();
        String checkoutBody = """
                {
                  "province": "HA_NOI",
                  "promotionCode": "TET2026",
                  "payFull": false,
                  "paymentMethod": "BANK_TRANSFER"
                }
                """;
        MvcResult checkoutRes = mockMvc.perform(post("/api/v1/checkout")
                        .cookie(sessionCookie)
                        .header("Idempotency-Key", idemKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentUrl").exists())
                .andReturn();

        JsonNode conf = objectMapper.readTree(checkoutRes.getResponse().getContentAsString());
        Long orderId = conf.get("orderId").asLong();
        String txRef = conf.get("transactionRef").asText();

        // Cart cleared
        mockMvc.perform(get("/api/v1/cart").cookie(sessionCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0));

        // Stock decremented atomically
        assertEquals(initialStock - 1, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());

        // Customer order cursor listing + detail + RBAC check
        mockMvc.perform(get("/api/v1/orders").param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(orderId));

        mockMvc.perform(get("/api/v1/orders/" + orderId)
                        .with(user("binh.tran@motoshop.vn").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        // 3. Bank Transfer Webhook confirms payment & transitions order to DEPOSITED
        String webhookPayload = String.format(
                "{\"eventId\":\"EVT-%d\",\"transactionRef\":\"%s\",\"amount\":%s,\"status\":\"PAID\"}",
                orderId, txRef, conf.get("depositAmount").asText());
        String sig = HmacUtil.hmacSha256("BANK_TEST_SECRET_2026", webhookPayload);

        mockMvc.perform(post("/api/v1/payments/bank-transfer/webhook")
                        .header("X-Webhook-Signature", sig)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(webhookPayload))
                .andExpect(status().isOk());

        assertEquals(OrderStatus.DEPOSITED, orderRepository.findById(orderId).orElseThrow().getStatus());
        assertEquals(PaymentStatus.SUCCESS, paymentRepository.findByTransactionRef(txRef).orElseThrow().getStatus());
    }

    @Test
    @WithMockUser(username = "an.nguyen@motoshop.vn", roles = "CUSTOMER")
    void customerCanCancelPendingOrderAndRestoreStockAtomically() throws Exception {
        VehicleVariant variant = variantRepository.findBySku("HND-WAV-WHT").orElseThrow();
        int initialStock = variant.getStockQty();

        String body = String.format("""
                {
                  "items": [{"variantId": %d, "quantity": 1}],
                  "province": "HA_NOI",
                  "payFull": false,
                  "paymentMethod": "CASH_AT_STORE"
                }
                """, variant.getId());
        MvcResult res = mockMvc.perform(post("/api/v1/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        Long orderId = objectMapper.readTree(res.getResponse().getContentAsString()).get("orderId").asLong();

        mockMvc.perform(post("/api/v1/orders/" + orderId + "/cancel"))
                .andExpect(status().isOk());

        Order cancelled = orderRepository.findById(orderId).orElseThrow();
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        assertEquals(initialStock, variantRepository.findById(variant.getId()).orElseThrow().getStockQty());

        mockMvc.perform(post("/api/v1/orders/" + orderId + "/cancel"))
                .andExpect(status().isConflict());
    }
}
