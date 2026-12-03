package com.motoshop.dto;

import com.motoshop.pattern.behavioral.strategy.InstallmentStrategyType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Form nhap lieu tinh gia lan banh va ke hoach tra gop.
 */
public class QuoteForm {

    @NotNull(message = "Vui lòng chọn mẫu xe")
    private Long vehicleId;

    private Long variantId;

    private String province = "HA_NOI";

    private List<Long> accessoryIds = new ArrayList<>();

    private Long insuranceId;

    private String promotionCode;

    @NotNull(message = "Vui lòng nhập tỷ lệ trả trước")
    @Min(value = 0, message = "Tỷ lệ trả trước từ 0% đến 90%")
    @Max(value = 90, message = "Tỷ lệ trả trước từ 0% đến 90%")
    private Integer downPaymentPercent = 20;

    @NotNull(message = "Vui lòng chọn kỳ hạn trả góp")
    @Min(value = 3, message = "Kỳ hạn tối thiểu 3 tháng")
    @Max(value = 60, message = "Kỳ hạn tối đa 60 tháng")
    private Integer installmentMonths = 12;

    @NotNull(message = "Vui lòng chọn phương thức trả góp")
    private InstallmentStrategyType installmentType = InstallmentStrategyType.REDUCING_BALANCE;

    @NotNull(message = "Vui lòng nhập lãi suất năm")
    @DecimalMin(value = "0.0", message = "Lãi suất không được âm")
    @DecimalMax(value = "50.0", message = "Lãi suất tối đa 50%/năm")
    private BigDecimal annualRatePercent = new BigDecimal("8.5");

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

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

    public Integer getDownPaymentPercent() {
        return downPaymentPercent;
    }

    public void setDownPaymentPercent(Integer downPaymentPercent) {
        this.downPaymentPercent = downPaymentPercent;
    }

    public Integer getInstallmentMonths() {
        return installmentMonths;
    }

    public void setInstallmentMonths(Integer installmentMonths) {
        this.installmentMonths = installmentMonths;
    }

    public InstallmentStrategyType getInstallmentType() {
        return installmentType;
    }

    public void setInstallmentType(InstallmentStrategyType installmentType) {
        this.installmentType = installmentType;
    }

    public BigDecimal getAnnualRatePercent() {
        return annualRatePercent;
    }

    public void setAnnualRatePercent(BigDecimal annualRatePercent) {
        this.annualRatePercent = annualRatePercent;
    }
}
