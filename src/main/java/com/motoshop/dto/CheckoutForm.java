package com.motoshop.dto;

import com.motoshop.model.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * Form thanh toan dat hang tai trang /checkout.
 */
public class CheckoutForm {

    private String province = "HA_NOI";

    private List<Long> accessoryIds = new ArrayList<>();

    private Long insuranceId;

    private String promotionCode;

    private boolean payFull = false;

    @NotNull(message = "Vui lòng chọn phương thức thanh toán")
    private PaymentMethod paymentMethod = PaymentMethod.VNPAY;

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public List<Long> getAccessoryIds() {
        return accessoryIds;
    }

    public void setAccessoryIds(List<Long> accessoryIds) {
        this.accessoryIds = accessoryIds != null ? accessoryIds : new ArrayList<>();
    }

    public Long getInsuranceId() {
        return insuranceId;
    }

    public void setInsuranceId(Long insuranceId) {
        this.insuranceId = insuranceId;
    }

    public String getPromotionCode() {
        return promotionCode;
    }

    public void setPromotionCode(String promotionCode) {
        this.promotionCode = promotionCode;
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
