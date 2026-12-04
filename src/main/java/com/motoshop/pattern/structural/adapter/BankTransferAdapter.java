package com.motoshop.pattern.structural.adapter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Adapter chuyen khoan ngan hang VietQR thuc te + xac thuc Webhook giao dich bien dong so du.
 */
@Component
public class BankTransferAdapter implements PaymentGateway {

    private final ObjectMapper objectMapper;
    private final String bankId;
    private final String accountNo;
    private final String accountName;
    private final String webhookSecret;

    public BankTransferAdapter(
            ObjectMapper objectMapper,
            @Value("${motoshop.payment.bank.bank-id:970436}") String bankId,
            @Value("${motoshop.payment.bank.account-no:1029384756}") String accountNo,
            @Value("${motoshop.payment.bank.account-name:CONG TY MOTOSHOP}") String accountName,
            @Value("${motoshop.payment.bank.webhook-secret:}") String webhookSecret) {
        this.objectMapper = objectMapper;
        this.bankId = bankId != null && !bankId.isBlank() ? bankId.trim() : "970436";
        this.accountNo = accountNo != null && !accountNo.isBlank() ? accountNo.trim() : "1029384756";
        this.accountName = accountName != null && !accountName.isBlank() ? accountName.trim() : "CONG TY MOTOSHOP";
        this.webhookSecret = webhookSecret != null ? webhookSecret.trim() : "";
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        long orderId = request.orderId() != null ? request.orderId() : 0L;
        String txRef = "MOTOSHOP" + orderId;
        long amount = request.amount() != null ? request.amount().longValue() : 0L;

        String qrUrl = "https://img.vietqr.io/image/"
                + URLEncoder.encode(bankId, StandardCharsets.UTF_8) + "-"
                + URLEncoder.encode(accountNo, StandardCharsets.UTF_8) + "-compact2.png"
                + "?amount=" + amount
                + "&addInfo=" + URLEncoder.encode(txRef, StandardCharsets.UTF_8)
                + "&accountName=" + URLEncoder.encode(accountName, StandardCharsets.UTF_8);

        return new PaymentResult(
                true,
                PaymentMethod.BANK_TRANSFER,
                PaymentStatus.PENDING,
                txRef,
                txRef,
                qrUrl,
                "Vui lòng chuyển khoản đúng nội dung " + txRef + " qua mã VietQR. Hệ thống tự động xác nhận qua webhook ngân hàng."
        );
    }

    @Override
    public PaymentResult refund(String transactionRef) {
        return new PaymentResult(
                true,
                PaymentMethod.BANK_TRANSFER,
                PaymentStatus.REFUNDED,
                transactionRef,
                transactionRef,
                null,
                "Đã ghi nhận hoàn tiền chuyển khoản cho mã " + transactionRef
        );
    }

    @Override
    public WebhookVerificationResult verifyWebhook(Map<String, String> queryParams,
                                                   String rawBody,
                                                   Map<String, String> headers) {
        if (rawBody == null || rawBody.isBlank() || webhookSecret.isBlank()) {
            return new WebhookVerificationResult(false, false, PaymentMethod.BANK_TRANSFER,
                    null, null, null, BigDecimal.ZERO, "Thiếu payload hoặc BANK_WEBHOOK_SECRET", "{\"ok\":false}");
        }
        String signature = headers != null ? headers.getOrDefault("x-webhook-signature", headers.getOrDefault("X-Webhook-Signature", "")) : "";
        String computed = HmacUtil.hmacSha256(webhookSecret, rawBody);
        boolean valid = HmacUtil.constantTimeEquals(signature, computed);
        if (!valid) {
            return new WebhookVerificationResult(false, false, PaymentMethod.BANK_TRANSFER,
                    null, null, null, BigDecimal.ZERO, "Chữ ký webhook ngân hàng không hợp lệ", "{\"ok\":false}");
        }

        try {
            Map<String, Object> body = objectMapper.readValue(rawBody, new TypeReference<>() {});
            String txRef = String.valueOf(body.getOrDefault("transactionRef", ""));
            String bankEventId = String.valueOf(body.getOrDefault("eventId", txRef));
            BigDecimal amount = body.get("amount") != null ? new BigDecimal(String.valueOf(body.get("amount"))) : BigDecimal.ZERO;
            boolean paid = "PAID".equalsIgnoreCase(String.valueOf(body.getOrDefault("status", "PAID")));
            return new WebhookVerificationResult(
                    true,
                    paid,
                    PaymentMethod.BANK_TRANSFER,
                    "BANK:" + bankEventId,
                    txRef,
                    txRef,
                    amount,
                    paid ? "Ngân hàng xác nhận đã nhận tiền chuyển khoản" : "Giao dịch chưa thanh toán",
                    "{\"ok\":true}"
            );
        } catch (Exception ex) {
            return new WebhookVerificationResult(false, false, PaymentMethod.BANK_TRANSFER,
                    null, null, null, BigDecimal.ZERO, "Payload webhook không hợp lệ", "{\"ok\":false}");
        }
    }
}
