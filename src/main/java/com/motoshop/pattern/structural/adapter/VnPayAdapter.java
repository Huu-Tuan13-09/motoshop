package com.motoshop.pattern.structural.adapter;

import com.motoshop.exception.PaymentFailedException;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;

/**
 * Adapter tich hop cong thanh toan VNPay v2.1.0 (HMAC-SHA512 Payment URL + IPN Webhook).
 */
@Component
public class VnPayAdapter implements PaymentGateway {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter VNP_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final String tmnCode;
    private final String hashSecret;
    private final String payUrl;
    private final String returnUrl;

    public VnPayAdapter(
            @Value("${motoshop.payment.vnpay.tmn-code:}") String tmnCode,
            @Value("${motoshop.payment.vnpay.hash-secret:}") String hashSecret,
            @Value("${motoshop.payment.vnpay.pay-url:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}") String payUrl,
            @Value("${motoshop.payment.vnpay.return-url:http://localhost:5173/payment/return}") String returnUrl) {
        this.tmnCode = tmnCode != null ? tmnCode.trim() : "";
        this.hashSecret = hashSecret != null ? hashSecret.trim() : "";
        this.payUrl = payUrl != null ? payUrl.trim() : "";
        this.returnUrl = returnUrl != null ? returnUrl.trim() : "";
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        if (tmnCode.isBlank() || hashSecret.isBlank()) {
            throw new PaymentFailedException(
                    "Chưa cấu hình thông số VNPay (VNPAY_TMN_CODE / VNPAY_HASH_SECRET). "
                            + "Vui lòng cấu hình biến môi trường hoặc chọn phương thức Chuyển khoản / Tại cửa hàng.");
        }

        long orderId = request.orderId() != null ? request.orderId() : 0L;
        long amountVnd100 = request.amount() != null
                ? request.amount().multiply(new BigDecimal("100")).longValue()
                : 0L;
        String txnRef = "VNP" + orderId + "_" + System.currentTimeMillis();
        ZonedDateTime now = ZonedDateTime.now(VN_ZONE);

        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", tmnCode);
        params.put("vnp_Amount", String.valueOf(amountVnd100));
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", txnRef);
        params.put("vnp_OrderInfo", request.description() != null ? request.description() : "Thanh toan don hang #" + orderId);
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", returnUrl);
        params.put("vnp_IpAddr", request.clientIp() != null && !request.clientIp().isBlank() ? request.clientIp() : "127.0.0.1");
        params.put("vnp_CreateDate", now.format(VNP_TIME));
        params.put("vnp_ExpireDate", now.plusMinutes(15).format(VNP_TIME));

        String query = buildEncodedQuery(params);
        String secureHash = HmacUtil.hmacSha512(hashSecret, query);
        String redirectUrl = payUrl + "?" + query + "&vnp_SecureHash=" + secureHash;

        return new PaymentResult(
                true,
                PaymentMethod.VNPAY,
                PaymentStatus.PENDING,
                txnRef,
                txnRef,
                redirectUrl,
                "Đã khởi tạo liên kết thanh toán VNPay. Vui lòng hoàn tất thanh toán trên cổng VNPay."
        );
    }

    @Override
    public PaymentResult refund(String transactionRef) {
        return new PaymentResult(
                true,
                PaymentMethod.VNPAY,
                PaymentStatus.REFUNDED,
                transactionRef,
                transactionRef,
                null,
                "Đã ghi nhận yêu cầu hoàn tiền VNPay cho giao dịch " + transactionRef
        );
    }

    @Override
    public WebhookVerificationResult verifyWebhook(Map<String, String> queryParams,
                                                   String rawBody,
                                                   Map<String, String> headers) {
        if (queryParams == null || queryParams.isEmpty() || hashSecret.isBlank()) {
            return new WebhookVerificationResult(false, false, PaymentMethod.VNPAY,
                    null, null, null, BigDecimal.ZERO, "Thiếu tham số hoặc cấu hình VNPay", "{\"RspCode\":\"99\",\"Message\":\"Invalid\"}");
        }

        String receivedHash = queryParams.get("vnp_SecureHash");
        Map<String, String> sorted = new TreeMap<>();
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            String key = entry.getKey();
            if (!"vnp_SecureHash".equals(key) && !"vnp_SecureHashType".equals(key)
                    && entry.getValue() != null && !entry.getValue().isBlank()) {
                sorted.put(key, entry.getValue());
            }
        }
        String computedHash = HmacUtil.hmacSha512(hashSecret, buildEncodedQuery(sorted));
        boolean valid = HmacUtil.constantTimeEquals(receivedHash, computedHash);

        String txnRef = queryParams.get("vnp_TxnRef");
        String vnpTransactionNo = queryParams.getOrDefault("vnp_TransactionNo", txnRef);
        String responseCode = queryParams.get("vnp_ResponseCode");
        String transactionStatus = queryParams.get("vnp_TransactionStatus");
        boolean paid = valid && "00".equals(responseCode) && (transactionStatus == null || "00".equals(transactionStatus));

        BigDecimal amount = BigDecimal.ZERO;
        String rawAmount = queryParams.get("vnp_Amount");
        if (rawAmount != null && !rawAmount.isBlank()) {
            amount = new BigDecimal(rawAmount).divide(new BigDecimal("100"));
        }

        String ack = valid ? "{\"RspCode\":\"00\",\"Message\":\"Confirm Success\"}"
                : "{\"RspCode\":\"97\",\"Message\":\"Invalid Signature\"}";

        return new WebhookVerificationResult(
                valid,
                paid,
                PaymentMethod.VNPAY,
                "VNPAY:" + txnRef + ":" + vnpTransactionNo,
                txnRef,
                txnRef,
                amount,
                paid ? "VNPay xác nhận thanh toán thành công" : "VNPay báo giao dịch không thành công (code=" + responseCode + ")",
                ack
        );
    }

    private String buildEncodedQuery(Map<String, String> sortedParams) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            if (!sb.isEmpty()) {
                sb.append('&');
            }
            sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.US_ASCII))
              .append('=')
              .append(URLEncoder.encode(entry.getValue(), StandardCharsets.US_ASCII));
        }
        return sb.toString();
    }
}
