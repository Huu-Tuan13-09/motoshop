package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Adapter thanh toan truc tiep tai cua hang MotoShop (nhan vien xac nhan thu tien khi khach den quay).
 */
@Component
public class CashAtStoreAdapter implements PaymentGateway {

    @Override
    public PaymentResult pay(PaymentRequest request) {
        long orderId = request.orderId() != null ? request.orderId() : 0L;
        String receiptCode = "STORE-ORD-" + orderId;
        return new PaymentResult(
                true,
                PaymentMethod.CASH_AT_STORE,
                PaymentStatus.PENDING,
                receiptCode,
                receiptCode,
                null,
                "Đã giữ xe thành công. Vui lòng thanh toán tại quầy thu ngân MotoShop với mã " + receiptCode + "."
        );
    }

    @Override
    public PaymentResult refund(String transactionRef) {
        return new PaymentResult(
                true,
                PaymentMethod.CASH_AT_STORE,
                PaymentStatus.REFUNDED,
                transactionRef,
                transactionRef,
                null,
                "Đã ghi nhận hoàn tiền tại quầy cho phiếu " + transactionRef
        );
    }

    @Override
    public WebhookVerificationResult verifyWebhook(Map<String, String> queryParams,
                                                   String rawBody,
                                                   Map<String, String> headers) {
        return new WebhookVerificationResult(
                false, false, PaymentMethod.CASH_AT_STORE,
                null, null, null, BigDecimal.ZERO,
                "Thanh toán tại quầy không sử dụng webhook từ bên thứ ba",
                "{\"ok\":false}"
        );
    }
}
