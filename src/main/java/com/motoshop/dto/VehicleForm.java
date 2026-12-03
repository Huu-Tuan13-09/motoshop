package com.motoshop.dto;

import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Form nhap lieu them/sua mau xe trong trang quan tri.
 */
public class VehicleForm {

    private Long id;

    @NotBlank(message = "Vui lòng nhập tên mẫu xe")
    @Size(max = 150, message = "Tên xe tối đa 150 ký tự")
    private String name;

    @NotNull(message = "Vui lòng chọn loại xe")
    private VehicleType vehicleType = VehicleType.MOTORBIKE;

    @NotNull(message = "Vui lòng chọn hãng xe")
    private Long brandId;

    @NotNull(message = "Vui lòng chọn danh mục")
    private Long categoryId;

    @NotNull(message = "Vui lòng nhập giá niêm yết")
    @DecimalMin(value = "1000000", message = "Giá xe phải từ 1.000.000 ₫ trở lên")
    private BigDecimal basePrice;

    @Min(value = 50, message = "Dung tích xi-lanh tối thiểu 50cc")
    private Integer engineCc = 110;

    private String fuelConsumption = "1.80 L/100km";

    private Integer weight = 100;

    private Integer seatHeight = 765;

    private String imageUrl;

    private String description;

    private VehicleStatus status = VehicleStatus.ACTIVE;

    // Thuoc tinh rieng cho xe so
    private Integer gearCount = 4;
    private String clutchType = "Ly hợp tự động";

    // Thuoc tinh rieng cho xe ga
    private Double trunkCapacity = 18.0;
    private Boolean smartKey = Boolean.FALSE;

    // Phien ban mau sac khoi tao (khi tao xe moi)
    private String initialColorName = "Đen Tiêu Chuẩn";
    private String initialColorHex = "#1e293b";
    private BigDecimal initialPriceAdjustment = BigDecimal.ZERO;
    private Integer initialStockQty = 5;
    private String initialSku;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public Integer getEngineCc() {
        return engineCc;
    }

    public void setEngineCc(Integer engineCc) {
        this.engineCc = engineCc;
    }

    public String getFuelConsumption() {
        return fuelConsumption;
    }

    public void setFuelConsumption(String fuelConsumption) {
        this.fuelConsumption = fuelConsumption;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public Integer getSeatHeight() {
        return seatHeight;
    }

    public void setSeatHeight(Integer seatHeight) {
        this.seatHeight = seatHeight;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    public Integer getGearCount() {
        return gearCount;
    }

    public void setGearCount(Integer gearCount) {
        this.gearCount = gearCount;
    }

    public String getClutchType() {
        return clutchType;
    }

    public void setClutchType(String clutchType) {
        this.clutchType = clutchType;
    }

    public Double getTrunkCapacity() {
        return trunkCapacity;
    }

    public void setTrunkCapacity(Double trunkCapacity) {
        this.trunkCapacity = trunkCapacity;
    }

    public Boolean getSmartKey() {
        return smartKey;
    }

    public void setSmartKey(Boolean smartKey) {
        this.smartKey = smartKey;
    }

    public String getInitialColorName() {
        return initialColorName;
    }

    public void setInitialColorName(String initialColorName) {
        this.initialColorName = initialColorName;
    }

    public String getInitialColorHex() {
        return initialColorHex;
    }

    public void setInitialColorHex(String initialColorHex) {
        this.initialColorHex = initialColorHex;
    }

    public BigDecimal getInitialPriceAdjustment() {
        return initialPriceAdjustment;
    }

    public void setInitialPriceAdjustment(BigDecimal initialPriceAdjustment) {
        this.initialPriceAdjustment = initialPriceAdjustment;
    }

    public Integer getInitialStockQty() {
        return initialStockQty;
    }

    public void setInitialStockQty(Integer initialStockQty) {
        this.initialStockQty = initialStockQty;
    }

    public String getInitialSku() {
        return initialSku;
    }

    public void setInitialSku(String initialSku) {
        this.initialSku = initialSku;
    }
}
