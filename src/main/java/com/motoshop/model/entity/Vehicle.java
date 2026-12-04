package com.motoshop.model.entity;

import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import com.motoshop.pattern.creational.prototype.VehiclePrototype;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Lop co so cho mau xe may moi (xe so va xe ga), dung Single Table Inheritance va soft-delete.
 */
@Entity
@Table(name = "vehicle")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "vehicle_type", discriminatorType = DiscriminatorType.STRING, length = 20)
@SQLRestriction("deleted = false")
public abstract class Vehicle implements VehiclePrototype {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, insertable = false, updatable = false, length = 20)
    private VehicleType vehicleType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "base_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "engine_cc")
    private Integer engineCc;

    @Column(name = "fuel_consumption", length = 50)
    private String fuelConsumption;

    private Integer weight;

    @Column(name = "seat_height")
    private Integer seatHeight;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VehicleStatus status = VehicleStatus.ACTIVE;

    @Column(nullable = false)
    private boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VehicleVariant> variants = new ArrayList<>();

    protected Vehicle() {
    }

    public abstract VehicleType getVehicleType();

    @Override
    public abstract Vehicle copy();

    protected void copyCommonFieldsTo(Vehicle target) {
        target.setId(null);
        target.setName((this.name != null ? this.name : "") + " (bản sao)");
        target.setBrand(this.brand);
        target.setCategory(this.category);
        target.setBasePrice(this.basePrice);
        target.setEngineCc(this.engineCc);
        target.setFuelConsumption(this.fuelConsumption);
        target.setWeight(this.weight);
        target.setSeatHeight(this.seatHeight);
        target.setImageUrl(this.imageUrl);
        target.setDescription(this.description);
        target.setStatus(VehicleStatus.DRAFT);

        List<VehicleVariant> clonedVariants = new ArrayList<>();
        if (this.variants != null) {
            for (VehicleVariant variant : this.variants) {
                clonedVariants.add(variant.copyFor(target));
            }
        }
        target.setVariants(clonedVariants);
    }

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

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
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

    public List<VehicleVariant> getVariants() {
        return variants;
    }

    public void setVariants(List<VehicleVariant> variants) {
        this.variants = variants;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
