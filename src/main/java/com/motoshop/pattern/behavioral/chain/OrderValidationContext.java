package com.motoshop.pattern.behavioral.chain;

import com.motoshop.model.entity.Promotion;
import com.motoshop.model.entity.User;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Ngu canh du lieu don hang truyen qua chuoi kiem tra Chain of Responsibility.
 */
public class OrderValidationContext {

    public record RequestedItem(VehicleVariant variant, int quantity) {
    }

    private User customer;
    private List<RequestedItem> items = List.of();
    private String promotionCode;
    private Promotion promotion;
    private LocalDate referenceDate = LocalDate.now();
    private BigDecimal totalPrice = BigDecimal.ZERO;
    private BigDecimal depositAmount = BigDecimal.ZERO;
    private boolean payFull = false;
    private PaymentMethod paymentMethod;

    public User getCustomer() {
        return customer;
    }

    public void setCustomer(User customer) {
        this.customer = customer;
    }

    public List<RequestedItem> getItems() {
        return items;
    }

    public void setItems(List<RequestedItem> items) {
        this.items = items != null ? items : List.of();
    }

    public String getPromotionCode() {
        return promotionCode;
    }

    public void setPromotionCode(String promotionCode) {
        this.promotionCode = promotionCode;
    }

    public Promotion getPromotion() {
        return promotion;
    }

    public void setPromotion(Promotion promotion) {
        this.promotion = promotion;
    }

    public LocalDate getReferenceDate() {
        return referenceDate;
    }

    public void setReferenceDate(LocalDate referenceDate) {
        this.referenceDate = referenceDate != null ? referenceDate : LocalDate.now();
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public boolean isPayFull() {
        return payFull;
    }

    public void setPayFull(boolean payFull) {
        this.payFull = payFull;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
