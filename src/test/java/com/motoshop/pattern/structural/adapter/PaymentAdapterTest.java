package com.motoshop.pattern.structural.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.motoshop.exception.PaymentFailedException;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern Adapter thuc te (VNPay HMAC-SHA512, MoMo HMAC-SHA256, VietQR + Webhook, CashAtStore).
 */
class PaymentAdapterTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void vnPayAdapterSignsPaymentUrlAndVerifiesValidAndTamperedIpn() {
        String secret = "TEST_VNPAY_SECRET_KEY_123456";
        VnPayAdapter vnPay = new VnPayAdapter(
                "TESTTMN01",
                secret,
                "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html",
                "http://localhost:5173/payment/return"
        );

        PaymentResult payResult = vnPay.pay(new PaymentRequest(
                101L, new BigDecimal("5000000"), "khach@motoshop.vn", "Dat coc don 101", "127.0.0.1", "idem-1"
        ));
        assertTrue(payResult.success());
        assertEquals(PaymentMethod.VNPAY, payResult.gateway());
        assertEquals(PaymentStatus.PENDING, payResult.status());
        assertNotNull(payResult.paymentUrl());
        assertTrue(payResult.paymentUrl().contains("vnp_SecureHash="));

        // Parse query params tu URL da ky va gia lap callback IPN tu VNPay
        Map<String, String> ipnParams = new TreeMap<>();
        String query = URI.create(payResult.paymentUrl()).getRawQuery();
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (!"vnp_SecureHash".equals(kv[0])) {
                ipnParams.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.US_ASCII));
            }
        }
        ipnParams.put("vnp_ResponseCode", "00");
        ipnParams.put("vnp_TransactionStatus", "00");
        ipnParams.put("vnp_TransactionNo", "14001234");

        StringBuilder sortedRaw = new StringBuilder();
        ipnParams.forEach((k, v) -> {
            if (!sortedRaw.isEmpty()) sortedRaw.append('&');
            sortedRaw.append(java.net.URLEncoder.encode(k, StandardCharsets.US_ASCII))
                    .append('=')
                    .append(java.net.URLEncoder.encode(v, StandardCharsets.US_ASCII));
        });
        ipnParams.put("vnp_SecureHash", HmacUtil.hmacSha512(secret, sortedRaw.toString()));

        WebhookVerificationResult validResult = vnPay.verifyWebhook(ipnParams, null, Map.of());
        assertTrue(validResult.signatureValid());
        assertTrue(validResult.paymentSucceeded());
        assertEquals(new BigDecimal("5000000"), validResult.amount());

        // Tampered amount phai bi tu choi chu ky
        ipnParams.put("vnp_Amount", "100");
        WebhookVerificationResult tampered = vnPay.verifyWebhook(ipnParams, null, Map.of());
        assertFalse(tampered.signatureValid());
        assertFalse(tampered.paymentSucceeded());
    }

    @Test
    void bankTransferAndCashAdaptersGenerateRealPaymentDataAndVerifyBankWebhook() {
        String bankSecret = "BANK_WEBHOOK_SECRET_999";
        BankTransferAdapter bank = new BankTransferAdapter(objectMapper, "970436", "1029384756", "MOTOSHOP", bankSecret);
        CashAtStoreAdapter cash = new CashAtStoreAdapter();

        PaymentResult bankRes = bank.pay(new PaymentRequest(55L, new BigDecimal("3500000"), "a@b.vn", "Coc"));
        assertTrue(bankRes.success());
        assertEquals(PaymentStatus.PENDING, bankRes.status());
        assertTrue(bankRes.paymentUrl().startsWith("https://img.vietqr.io/image/970436-1029384756"));

        String rawPayload = "{\"eventId\":\"EVT-55\",\"transactionRef\":\"MOTOSHOP55\",\"amount\":3500000,\"status\":\"PAID\"}";
        String sig = HmacUtil.hmacSha256(bankSecret, rawPayload);
        WebhookVerificationResult webhook = bank.verifyWebhook(Map.of(), rawPayload, Map.of("X-Webhook-Signature", sig));
        assertTrue(webhook.signatureValid());
        assertTrue(webhook.paymentSucceeded());
        assertEquals("MOTOSHOP55", webhook.transactionRef());

        PaymentResult cashRes = cash.pay(new PaymentRequest(55L, new BigDecimal("3500000"), "a@b.vn", "Coc"));
        assertTrue(cashRes.success());
        assertEquals("STORE-ORD-55", cashRes.transactionRef());
    }

    @Test
    void unconfiguredOnlineGatewaysThrowExplicitConfigurationErrorAndRegistryGuardsInvalidMethod() {
        VnPayAdapter unconfiguredVnPay = new VnPayAdapter("", "", "", "");
        MomoAdapter unconfiguredMomo = new MomoAdapter(RestClient.create(), objectMapper, "", "", "", "", "", "");

        PaymentRequest req = new PaymentRequest(1L, new BigDecimal("1000000"), "a@b.vn", "Test");
        assertThrows(PaymentFailedException.class, () -> unconfiguredVnPay.pay(req));
        assertThrows(PaymentFailedException.class, () -> unconfiguredMomo.pay(req));

        PaymentGatewayRegistry registry = new PaymentGatewayRegistry(
                unconfiguredVnPay, unconfiguredMomo, new BankTransferAdapter(objectMapper, "970436", "123", "MS", ""), new CashAtStoreAdapter());
        assertThrows(IllegalArgumentException.class, () -> registry.getGateway((PaymentMethod) null));
        assertThrows(IllegalArgumentException.class, () -> registry.getGateway("CRYPTO"));
    }
}
