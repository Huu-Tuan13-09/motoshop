package com.motoshop.pattern.structural.adapter;

/**
 * <h3>Design Pattern: Adapter (Structural)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Mỗi cổng thanh toán (VNPay, MoMo, chuyển khoản ngân hàng,
 * thanh toán tại cửa hàng) có chữ ký hàm, kiểu dữ liệu tham số và cấu trúc kết quả trả về khác nhau.
 * Cần đưa tất cả về một interface thống nhất để {@code CheckoutFacade} gọi đồng nhất.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code PaymentGateway}: Target interface chuẩn hóa {@link #pay(PaymentRequest)} và {@link #refund(String)}.</li>
 *   <li>{@link VnPayMockClient}, {@link MomoMockClient}, {@link BankTransferMockClient},
 *   {@link CashAtStoreMockClient}: Adaptee mô phỏng SDK riêng của từng cổng.</li>
 *   <li>{@link VnPayAdapter}, {@link MomoAdapter}, {@link BankTransferAdapter},
 *   {@link CashAtStoreAdapter}: Adapter chuyển đổi tham số và kết quả.</li>
 *   <li>{@link PaymentGatewayRegistry}: Tra cứu Adapter theo {@link com.motoshop.model.enums.PaymentMethod}.</li>
 * </ul>
 */
public interface PaymentGateway {

    PaymentResult pay(PaymentRequest request);

    PaymentResult refund(String transactionRef);
}
