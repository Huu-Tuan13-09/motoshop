package com.motoshop.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Phien ban mau sac va ton kho cua mot mau xe.
 */
@Entity
@Table(name = "vehicle_variant")
public class VehicleVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "color_name", nullable = false, length = 60)
    private String colorName;

    @Column(name = "color_hex", length = 16)
    private String colorHex;

    @Column(name = "price_adjustment", nullable = false, precision = 15, scale = 2)
    private BigDecimal priceAdjustment = BigDecimal.ZERO;

    @Column(name = "stock_qty", nullable = false)
    private Integer stockQty = 0;

    @Column(nullable = false, unique = true, length = 60)
    private String sku;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    public VehicleVariant() {
    }

    /**
     * Tao ban sao sau cua phien ban mau sac gan voi mau xe moi.
     */
    public VehicleVariant copyFor(Vehicle targetVehicle) {
        VehicleVariant copy = new VehicleVariant();
        copy.setId(null);
        copy.setVehicle(targetVehicle);
        copy.setColorName(this.colorName);
        copy.setColorHex(this.colorHex);
        copy.setPriceAdjustment(this.priceAdjustment);
        copy.setStockQty(this.stockQty);
        copy.setSku((this.sku != null ? this.sku : "SKU") + "-COPY");
        return copy;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
