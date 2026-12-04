package com.motoshop.pattern.structural.adapter;

import java.util.Map;

/**
 * <h3>Design Pattern: Adapter (Structural)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Mỗi cổng thanh toán thực tế (VNPay v2.1, MoMo v2 API,
 * chuyển khoản VietQR + Webhook, thanh toán tại cửa hàng) có giao thức HTTP, thuật toán ký HMAC
 * và định dạng IPN webhook khác nhau. Adapter chuẩn hóa tất cả về cùng interface {@code PaymentGateway}.</p>
 */
public interface PaymentGateway {

    PaymentResult pay(PaymentRequest request);

    PaymentResult refund(String transactionRef);

    WebhookVerificationResult verifyWebhook(Map<String, String> queryParams,
                                            String rawBody,
                                            Map<String, String> headers);
}
