package com.motoshop.pattern.creational.builder;

import com.motoshop.model.entity.Accessory;
import com.motoshop.model.entity.InsurancePackage;
import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.OrderAccessory;
import com.motoshop.model.entity.OrderItem;
import com.motoshop.model.entity.Promotion;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * <h3>Design Pattern: Builder (Creational)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Một đơn hàng mua xe máy ({@link Order}) gồm nhiều thành phần
 * bắt buộc và tùy chọn (khách hàng, danh sách xe/màu, phụ kiện kèm theo, gói bảo hiểm,
 * mã khuyến mãi, tỉnh đăng ký, tiền cọc, tổng giá, phương thức thanh toán).
 * Dùng constructor nhiều tham số dễ nhầm thứ tự và khó kiểm tra tính hợp lệ.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code OrderBuilder}: Builder cung cấp API fluent từng bước và kiểm tra điều kiện
 *   bắt buộc trong {@link #build()} trước khi tạo đối tượng {@link Order}.</li>
 *   <li>{@link Order}: Product được lắp ghép hoàn chỉnh với {@link OrderItem} và {@link OrderAccessory}.</li>
 * </ul>
 */
public class OrderBuilder {

    private User customer;
    private final List<PendingItem> pendingItems = new ArrayList<>();
    private final List<Accessory> accessories = new ArrayList<>();
    private InsurancePackage insurance;
    private Promotion promotion;
    private String province = "HA_NOI";
    private PaymentMethod paymentMethod;
    private BigDecimal depositAmount;
    private BigDecimal totalPrice;

    public OrderBuilder forCustomer(User customer) {
        this.customer = customer;
        return this;
    }

    public OrderBuilder addVehicle(VehicleVariant variant, int quantity) {
        if (variant == null) {
            throw new IllegalArgumentException("Phiên bản xe không được null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng xe phải lớn hơn 0");
        }
        this.pendingItems.add(new PendingItem(variant, quantity));
        return this;
    }

    public OrderBuilder withAccessories(List<Accessory> accessories) {
        this.accessories.clear();
        if (accessories != null) {
            for (Accessory acc : accessories) {
                if (acc != null) {
                    this.accessories.add(acc);
                }
            }
        }
        return this;
    }

    public OrderBuilder withInsurance(InsurancePackage insurance) {
        this.insurance = insurance;
        return this;
    }

    public OrderBuilder withPromotion(Promotion promotion) {
        this.promotion = promotion;
        return this;
    }

    public OrderBuilder withProvince(String province) {
        if (province != null && !province.isBlank()) {
            this.province = province.trim().toUpperCase();
        }
        return this;
    }

    public OrderBuilder withPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
        return this;
    }

    public OrderBuilder withDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
        return this;
    }

    public OrderBuilder withTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
        return this;
    }

    /**
     * Kiem tra du lieu bat buoc va dung doi tuong {@link Order} hoan chinh.
     */
    public Order build() {
        if (customer == null) {
            throw new IllegalStateException("Đơn hàng phải có thông tin khách hàng");
        }
        if (pendingItems.isEmpty()) {
            throw new IllegalStateException("Đơn hàng phải có ít nhất một xe");
        }
        if (paymentMethod == null) {
            throw new IllegalStateException("Đơn hàng phải có phương thức thanh toán");
        }

        Order order = new Order();
        order.setUser(customer);
        order.setStatus(OrderStatus.PENDING);
        order.setPromotion(promotion);
        order.setInsurance(insurance);
        order.setProvince(province);
        order.setPaymentMethod(paymentMethod);
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal computedVehicleSubtotal = BigDecimal.ZERO;
        for (PendingItem pending : pendingItems) {
            VehicleVariant variant = pending.variant();
            BigDecimal base = (variant.getVehicle() != null && variant.getVehicle().getBasePrice() != null)
                    ? variant.getVehicle().getBasePrice() : BigDecimal.ZERO;
            BigDecimal adj = variant.getPriceAdjustment() != null ? variant.getPriceAdjustment() : BigDecimal.ZERO;
            BigDecimal unitPrice = base.add(adj);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setVariant(variant);
            item.setQuantity(pending.quantity());
            item.setUnitPrice(unitPrice);
            order.getItems().add(item);

            computedVehicleSubtotal = computedVehicleSubtotal.add(
                    unitPrice.multiply(BigDecimal.valueOf(pending.quantity()))
            );
        }

        BigDecimal accessorySubtotal = BigDecimal.ZERO;
        for (Accessory acc : accessories) {
            OrderAccessory oa = new OrderAccessory();
            oa.setOrder(order);
            oa.setAccessory(acc);
            order.getAccessories().add(oa);
            if (acc.getPrice() != null) {
                accessorySubtotal = accessorySubtotal.add(acc.getPrice());
            }
        }

        BigDecimal insurancePrice = (insurance != null && insurance.getPrice() != null)
                ? insurance.getPrice() : BigDecimal.ZERO;
        BigDecimal fallbackTotal = computedVehicleSubtotal.add(accessorySubtotal).add(insurancePrice);

        BigDecimal finalTotal = totalPrice != null ? totalPrice : fallbackTotal;
        BigDecimal finalDeposit = depositAmount != null ? depositAmount : finalTotal;
        order.setTotalPrice(finalTotal);
        order.setDepositAmount(finalDeposit);
        return order;
    }

    private record PendingItem(VehicleVariant variant, int quantity) {
    }
}
