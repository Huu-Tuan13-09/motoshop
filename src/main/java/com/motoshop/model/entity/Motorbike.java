package com.motoshop.model.entity;

import com.motoshop.model.enums.VehicleType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Thuc the xe so (co so cap so va kieu ly hop).
 */
@Entity
@DiscriminatorValue("MOTORBIKE")
public class Motorbike extends Vehicle {

    @Column(name = "gear_count")
    private Integer gearCount;

    @Column(name = "clutch_type", length = 60)
    private String clutchType;

    public Motorbike() {
    }

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.MOTORBIKE;
    }

    @Override
    public Motorbike copy() {
        Motorbike clone = new Motorbike();
        copyCommonFieldsTo(clone);
        clone.setGearCount(this.gearCount);
        clone.setClutchType(this.clutchType);
        return clone;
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
}
