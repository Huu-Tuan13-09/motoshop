package com.motoshop.pattern.structural.decorator;

import java.math.BigDecimal;
import java.util.List;

/**
 * <h3>Design Pattern: Decorator (Structural)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Giá lăn bánh của một chiếc xe máy gồm nhiều khoản tùy chọn
 * kết hợp linh hoạt theo lựa chọn của khách hàng (phụ kiện, gói bảo hiểm, lệ phí đăng ký
 * theo tỉnh/thành và mã khuyến mãi). Nếu tạo lớp con cho từng tổ hợp sẽ dẫn đến bùng nổ lớp.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code PriceComponent}: Component chung trả về tổng giá {@link #getPrice()} và bảng kê
 *   từng dòng {@link #getBreakdown()}.</li>
 *   <li>{@link BaseVehiclePrice}: ConcreteComponent giữ giá gốc xe cộng chênh lệch màu sắc.</li>
 *   <li>{@link PriceDecorator}: Decorator trừu tượng bọc một {@code PriceComponent}.</li>
 *   <li>{@link RegistrationFeeDecorator}, {@link AccessoryDecorator}, {@link InsuranceDecorator},
 *   {@link PromotionDecorator}: ConcreteDecorator cộng/trừ từng khoản chi phí tương ứng.</li>
 * </ul>
 */
public interface PriceComponent {

    BigDecimal getPrice();

    BigDecimal getVehicleBasePrice();

    List<PriceLine> getBreakdown();
}
