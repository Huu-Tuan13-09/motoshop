package com.motoshop.model.entity;

import com.motoshop.model.enums.VehicleType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Thuc the xe tay ga (co dung tich cop va khoa thong minh Smart Key).
 */
@Entity
@DiscriminatorValue("SCOOTER")
public class Scooter extends Vehicle {

    @Column(name = "trunk_capacity")
    private Double trunkCapacity;

    @Column(name = "smart_key")
    private Boolean smartKey;

    public Scooter() {
    }

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.SCOOTER;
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
}
