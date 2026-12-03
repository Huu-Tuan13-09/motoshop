package com.motoshop.dto;

import com.motoshop.model.enums.PromotionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Form tao va cap nhat ma khuyen mai cho Admin.
 */
public class PromotionForm {

    private Long id;

    @NotBlank(message = "Mã khuyến mãi không được để trống.")
    private String code;

    @NotNull(message = "Vui lòng chọn loại khuyến mãi.")
    private PromotionType type = PromotionType.FIXED;

    @NotNull(message = "Giá trị khuyến mãi không được để trống.")
    @DecimalMin(value = "0.01", message = "Giá trị khuyến mãi phải lớn hơn 0.")
    private BigDecimal promoValue;

    @NotNull(message = "Vui lòng chọn ngày bắt đầu.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate validFrom;

    @NotNull(message = "Vui lòng chọn ngày kết thúc.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate validTo;

    private boolean active = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public PromotionType getType() {
        return type;
    }

    public void setType(PromotionType type) {
        this.type = type;
    }

    public BigDecimal getPromoValue() {
        return promoValue;
    }

    public void setPromoValue(BigDecimal promoValue) {
        this.promoValue = promoValue;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setValidTo(LocalDate validTo) {
        this.validTo = validTo;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
