package com.motoshop.pattern.behavioral.chain;

import com.motoshop.exception.OrderValidationException;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.Promotion;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PromotionType;
import com.motoshop.model.enums.VehicleStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern Chain of Responsibility ({@link OrderValidationHandler} va 5 mat xich).
 */
class OrderValidationChainTest {

    private final OrderValidationHandler chain = OrderValidationChainFactory.createDefaultChain();

    @Test
    void validContextPassesThroughEntireChain() {
        OrderValidationContext ctx = validContext();
        assertDoesNotThrow(() -> chain.handle(ctx));
    }

    @Test
    void customerValidatorCatchesMissingPhone() {
        OrderValidationContext ctx = validContext();
        ctx.getCustomer().setPhone(" ");
        OrderValidationException ex = assertThrows(OrderValidationException.class, () -> chain.handle(ctx));
        assertTrue(ex.getMessage().contains("số điện thoại"));
    }

    @Test
    void stockValidatorCatchesInsufficientStock() {
        OrderValidationContext ctx = validContext();
        ctx.setItems(List.of(new OrderValidationContext.RequestedItem(ctx.getItems().get(0).variant(), 99)));
        OrderValidationException ex = assertThrows(OrderValidationException.class, () -> chain.handle(ctx));
        assertTrue(ex.getMessage().contains("trong kho"));
    }

    @Test
    void promotionValidatorCatchesExpiredCode() {
        OrderValidationContext ctx = validContext();
        ctx.setPromotionCode("OLD2024");
        ctx.getPromotion().setValidTo(LocalDate.of(2024, 12, 31));
        ctx.setReferenceDate(LocalDate.of(2026, 6, 1));
        OrderValidationException ex = assertThrows(OrderValidationException.class, () -> chain.handle(ctx));
        assertTrue(ex.getMessage().contains("hết hạn"));
    }

    @Test
    void depositValidatorCatchesBelowMinimumDepositPercent() {
        OrderValidationContext ctx = validContext();
        ctx.setPayFull(false);
        ctx.setTotalPrice(new BigDecimal("20000000"));
        ctx.setDepositAmount(new BigDecimal("1000000")); // < 10% (2.000.000)
        OrderValidationException ex = assertThrows(OrderValidationException.class, () -> chain.handle(ctx));
        assertTrue(ex.getMessage().contains("10%"));
    }

    @Test
    void paymentMethodValidatorCatchesMissingMethod() {
        OrderValidationContext ctx = validContext();
        ctx.setPaymentMethod(null);
        OrderValidationException ex = assertThrows(OrderValidationException.class, () -> chain.handle(ctx));
        assertTrue(ex.getMessage().contains("phương thức thanh toán"));
    }

    private OrderValidationContext validContext() {
        User customer = new User();
        customer.setFullName("Nguyễn Văn A");
        customer.setPhone("0912345678");
        customer.setEnabled(true);

        Motorbike bike = new Motorbike();
        bike.setName("Honda Wave Alpha");
        bike.setBasePrice(new BigDecimal("18500000"));
        bike.setStatus(VehicleStatus.ACTIVE);

        VehicleVariant variant = new VehicleVariant();
        variant.setVehicle(bike);
        variant.setColorName("Đỏ");
        variant.setStockQty(5);

        Promotion promo = new Promotion();
        promo.setCode("TET2026");
        promo.setType(PromotionType.FIXED);
        promo.setPromoValue(new BigDecimal("1000000"));
        promo.setValidFrom(LocalDate.of(2026, 1, 1));
        promo.setValidTo(LocalDate.of(2027, 12, 31));
        promo.setActive(true);

        OrderValidationContext ctx = new OrderValidationContext();
        ctx.setCustomer(customer);
        ctx.setItems(List.of(new OrderValidationContext.RequestedItem(variant, 1)));
        ctx.setPromotionCode("TET2026");
        ctx.setPromotion(promo);
        ctx.setReferenceDate(LocalDate.of(2026, 6, 1));
        ctx.setTotalPrice(new BigDecimal("18500000"));
        ctx.setDepositAmount(new BigDecimal("2000000"));
        ctx.setPayFull(false);
        ctx.setPaymentMethod(PaymentMethod.VNPAY);
        return ctx;
    }
}
