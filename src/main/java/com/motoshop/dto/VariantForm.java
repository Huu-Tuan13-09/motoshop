package com.motoshop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Form them phien ban mau sac moi cho mot mau xe trong quan tri.
 */
public class VariantForm {

    @NotBlank(message = "Vui lòng nhập tên màu")
    private String colorName;

    private String colorHex = "#1e293b";

    @NotNull(message = "Vui lòng nhập chênh lệch giá")
    private BigDecimal priceAdjustment = BigDecimal.ZERO;

    @NotNull(message = "Vui lòng nhập số lượng tồn")
    @Min(value = 0, message = "Số lượng tồn không được âm")
    private Integer stockQty = 5;

    @NotBlank(message = "Vui lòng nhập mã SKU")
    private String sku;

    public String getColorName() {
        return colorName;
    }

    public void setColorName(String colorName) {
        this.colorName = colorName;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public BigDecimal getPriceAdjustment() {
        return priceAdjustment;
    }

    public void setPriceAdjustment(BigDecimal priceAdjustment) {
        this.priceAdjustment = priceAdjustment;
    }

    public Integer getStockQty() {
        return stockQty;
    }

    public void setStockQty(Integer stockQty) {
        this.stockQty = stockQty;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }
}
