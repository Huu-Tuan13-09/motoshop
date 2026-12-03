package com.motoshop.pattern.creational.builder;

import com.motoshop.model.entity.Accessory;
import com.motoshop.model.entity.InsurancePackage;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.Order;
import com.motoshop.model.entity.Promotion;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PromotionType;
import com.motoshop.model.enums.Role;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern Builder ({@link OrderBuilder}).
 */
class OrderBuilderTest {

    @Test
    void buildValidOrderPopulatesAllFieldsAndAssociations() {
        User customer = sampleCustomer();
        VehicleVariant variant = sampleVariant();
        Accessory helmet = new Accessory();
        helmet.setName("Mũ bảo hiểm");
        helmet.setPrice(new BigDecimal("550000"));
        InsurancePackage ins = new InsurancePackage();
        ins.setName("TNDS");
        ins.setPrice(new BigDecimal("66000"));
        Promotion promo = new Promotion();
        promo.setCode("TET2026");
        promo.setType(PromotionType.FIXED);
        promo.setPromoValue(new BigDecimal("1000000"));

        Order order = new OrderBuilder()
                .forCustomer(customer)
                .addVehicle(variant, 2)
                .withAccessories(List.of(helmet))
                .withInsurance(ins)
                .withPromotion(promo)
                .withProvince("tp_hcm")
                .withPaymentMethod(PaymentMethod.VNPAY)
                .withTotalPrice(new BigDecimal("40000000"))
                .withDepositAmount(new BigDecimal("4000000"))
                .build();

        assertSame(customer, order.getUser());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals("TP_HCM", order.getProvince());
        assertEquals(PaymentMethod.VNPAY, order.getPaymentMethod());
        assertEquals(0, new BigDecimal("40000000").compareTo(order.getTotalPrice()));
        assertEquals(0, new BigDecimal("4000000").compareTo(order.getDepositAmount()));
        assertEquals(1, order.getItems().size());
        assertSame(order, order.getItems().get(0).getOrder());
        assertEquals(2, order.getItems().get(0).getQuantity());
        assertEquals(0, new BigDecimal("19000000").compareTo(order.getItems().get(0).getUnitPrice()));
        assertEquals(1, order.getAccessories().size());
        assertSame(order, order.getAccessories().get(0).getOrder());
        assertSame(ins, order.getInsurance());
        assertSame(promo, order.getPromotion());
    }

    @Test
    void buildThrowsWhenMandatoryFieldsAreMissing() {
        User customer = sampleCustomer();
        VehicleVariant variant = sampleVariant();

        // Thieu khach hang
        OrderBuilder missingCustomer = new OrderBuilder()
                .addVehicle(variant, 1)
                .withPaymentMethod(PaymentMethod.MOMO);
        assertThrows(IllegalStateException.class, missingCustomer::build);

        // Thieu xe
        OrderBuilder missingVehicle = new OrderBuilder()
                .forCustomer(customer)
                .withPaymentMethod(PaymentMethod.MOMO);
        assertThrows(IllegalStateException.class, missingVehicle::build);

        // Thieu phuong thuc thanh toan
        OrderBuilder missingPayment = new OrderBuilder()
                .forCustomer(customer)
                .addVehicle(variant, 1);
        assertThrows(IllegalStateException.class, missingPayment::build);
    }

    private User sampleCustomer() {
        User user = new User();
        user.setEmail("khach@motoshop.vn");
        user.setFullName("Nguyễn Văn A");
        user.setPhone("0912345678");
        user.setRole(Role.CUSTOMER);
        return user;
    }

    private VehicleVariant sampleVariant() {
        Motorbike bike = new Motorbike();
        bike.setName("Honda Wave");
        bike.setBasePrice(new BigDecimal("18500000"));
        VehicleVariant variant = new VehicleVariant();
        variant.setVehicle(bike);
        variant.setColorName("Đen");
        variant.setPriceAdjustment(new BigDecimal("500000"));
        variant.setStockQty(5);
        variant.setSku("WAV-BLK");
        return variant;
    }
}
