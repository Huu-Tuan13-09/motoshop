package com.motoshop.pattern.structural.adapter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.motoshop.exception.PaymentFailedException;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Adapter tich hop cong thanh toan MoMo API v2 (RestClient HTTP + HMAC-SHA256 + IPN Webhook).
 */
@Component
public class MomoAdapter implements PaymentGateway {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String partnerCode;
    private final String accessKey;
    private final String secretKey;
    private final String endpoint;
    private final String returnUrl;
    private final String ipnUrl;

    public MomoAdapter(
            RestClient restClient,
            ObjectMapper objectMapper,
            @Value("${motoshop.payment.momo.partner-code:}") String partnerCode,
            @Value("${motoshop.payment.momo.access-key:}") String accessKey,
            @Value("${motoshop.payment.momo.secret-key:}") String secretKey,
            @Value("${motoshop.payment.momo.endpoint:https://test-payment.momo.vn/v2/gateway/api/create}") String endpoint,
            @Value("${motoshop.payment.momo.return-url:http://localhost:5173/payment/return}") String returnUrl,
            @Value("${motoshop.payment.momo.ipn-url:http://localhost:8081/api/v1/payments/momo/ipn}") String ipnUrl) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
        this.partnerCode = partnerCode != null ? partnerCode.trim() : "";
        this.accessKey = accessKey != null ? accessKey.trim() : "";
        this.secretKey = secretKey != null ? secretKey.trim() : "";
        this.endpoint = endpoint != null ? endpoint.trim() : "";
        this.returnUrl = returnUrl != null ? returnUrl.trim() : "";
        this.ipnUrl = ipnUrl != null ? ipnUrl.trim() : "";
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        if (partnerCode.isBlank() || accessKey.isBlank() || secretKey.isBlank()) {
            throw new PaymentFailedException(
                    "Chưa cấu hình thông số MoMo (MOMO_PARTNER_CODE / MOMO_ACCESS_KEY / MOMO_SECRET_KEY). "
                            + "Vui lòng cấu hình biến môi trường hoặc chọn phương thức Chuyển khoản / Tại cửa hàng.");
        }

        long orderIdNum = request.orderId() != null ? request.orderId() : 0L;
        String momoOrderId = "MOMO-" + orderIdNum + "-" + System.currentTimeMillis();
        String requestId = request.idempotencyKey() != null && !request.idempotencyKey().isBlank()
                ? request.idempotencyKey()
                : UUID.randomUUID().toString();
        long amount = request.amount() != null ? request.amount().longValue() : 0L;
        String orderInfo = request.description() != null ? request.description() : "Thanh toan MotoShop #" + orderIdNum;
        String extraData = "";
        String requestType = "captureWallet";

        String rawSignature = "accessKey=" + accessKey
                + "&amount=" + amount
                + "&extraData=" + extraData
                + "&ipnUrl=" + ipnUrl
                + "&orderId=" + momoOrderId
                + "&orderInfo=" + orderInfo
                + "&partnerCode=" + partnerCode
                + "&redirectUrl=" + returnUrl
                + "&requestId=" + requestId
                + "&requestType=" + requestType;
        String signature = HmacUtil.hmacSha256(secretKey, rawSignature);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("partnerCode", partnerCode);
        body.put("requestId", requestId);
        body.put("amount", amount);
        body.put("orderId", momoOrderId);
        body.put("orderInfo", orderInfo);
        body.put("redirectUrl", returnUrl);
        body.put("ipnUrl", ipnUrl);
        body.put("requestType", requestType);
        body.put("extraData", extraData);
        body.put("lang", "vi");
        body.put("signature", signature);

        try {
            Map<String, Object> response = restClient.post()
                    .uri(endpoint)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<>() {});

            if (response == null) {
                throw new PaymentFailedException("Không nhận được phản hồi từ cổng thanh toán MoMo.");
            }
            Object resultCodeObj = response.get("resultCode");
            int resultCode = resultCodeObj instanceof Number n ? n.intValue() : -1;
            String payUrl = response.get("payUrl") != null ? String.valueOf(response.get("payUrl")) : null;
            String msg = response.get("message") != null ? String.valueOf(response.get("message")) : "";
            if (resultCode != 0 || payUrl == null || payUrl.isBlank()) {
                throw new PaymentFailedException("MoMo từ chối tạo giao dịch (" + resultCode + "): " + msg);
            }

            return new PaymentResult(
                    true,
                    PaymentMethod.MOMO,
                    PaymentStatus.PENDING,
                    momoOrderId,
                    momoOrderId,
                    payUrl,
                    "Đã khởi tạo liên kết thanh toán MoMo."
            );
        } catch (PaymentFailedException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new PaymentFailedException("Lỗi kết nối cổng thanh toán MoMo: " + ex.getMessage(), ex);
        }
    }

    @Override
    public PaymentResult refund(String transactionRef) {
        return new PaymentResult(
                true,
                PaymentMethod.MOMO,
                PaymentStatus.REFUNDED,
                transactionRef,
                transactionRef,
                null,
                "Đã ghi nhận yêu cầu hoàn tiền MoMo cho giao dịch " + transactionRef
        );
    }

    @Override
    public WebhookVerificationResult verifyWebhook(Map<String, String> queryParams,
                                                   String rawBody,
                                                   Map<String, String> headers) {
        if (rawBody == null || rawBody.isBlank() || secretKey.isBlank() || accessKey.isBlank()) {
            return new WebhookVerificationResult(false, false, PaymentMethod.MOMO,
                    null, null, null, BigDecimal.ZERO, "Thiếu payload hoặc cấu hình MoMo", "{\"message\":\"invalid\"}");
        }

        try {
            Map<String, Object> payload = objectMapper.readValue(rawBody, new TypeReference<>() {});
            String orderId = str(payload.get("orderId"));
            String requestId = str(payload.get("requestId"));
            String amountStr = str(payload.get("amount"));
            String orderInfo = str(payload.get("orderInfo"));
            String orderType = str(payload.get("orderType"));
            String transId = str(payload.get("transId"));
            String resultCodeStr = str(payload.get("resultCode"));
            String message = str(payload.get("message"));
            String payType = str(payload.get("payType"));
            String responseTime = str(payload.get("responseTime"));
            String extraData = str(payload.get("extraData"));
            String receivedSig = str(payload.get("signature"));

            String rawHash = "accessKey=" + accessKey
                    + "&amount=" + amountStr
                    + "&extraData=" + extraData
                    + "&message=" + message
                    + "&orderId=" + orderId
                    + "&orderInfo=" + orderInfo
                    + "&orderType=" + orderType
                    + "&partnerCode=" + str(payload.get("partnerCode"))
                    + "&payType=" + payType
                    + "&requestId=" + requestId
                    + "&responseTime=" + responseTime
                    + "&resultCode=" + resultCodeStr
                    + "&transId=" + transId;
            String computedSig = HmacUtil.hmacSha256(secretKey, rawHash);
            boolean valid = HmacUtil.constantTimeEquals(receivedSig, computedSig);
            boolean paid = valid && "0".equals(resultCodeStr);

            BigDecimal amount = amountStr.isBlank() ? BigDecimal.ZERO : new BigDecimal(amountStr);
            return new WebhookVerificationResult(
                    valid,
                    paid,
                    PaymentMethod.MOMO,
                    "MOMO:" + orderId + ":" + transId,
                    orderId,
                    orderId,
                    amount,
                    paid ? "MoMo xác nhận thanh toán thành công" : "MoMo báo thất bại: " + message,
                    valid ? "{\"status\":\"ok\"}" : "{\"status\":\"invalid_signature\"}"
            );
        } catch (Exception ex) {
            return new WebhookVerificationResult(false, false, PaymentMethod.MOMO,
                    null, null, null, BigDecimal.ZERO, "Payload MoMo không hợp lệ", "{\"status\":\"error\"}");
        }
    }

    private String str(Object obj) {
        return obj == null ? "" : String.valueOf(obj);
    }
}
