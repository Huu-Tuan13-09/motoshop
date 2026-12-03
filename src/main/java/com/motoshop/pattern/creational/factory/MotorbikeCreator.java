package com.motoshop.pattern.creational.factory;

import com.motoshop.dto.VehicleForm;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.Vehicle;

/**
 * ConcreteCreator khoi tao doi tuong {@link Motorbike} (xe so).
 */
public class MotorbikeCreator extends VehicleCreator {

    @Override
    public Vehicle createVehicle(VehicleForm form) {
        Motorbike motorbike = new Motorbike();
        populateCommonFields(motorbike, form, "/img/placeholder-moto.svg");
        motorbike.setGearCount(form.getGearCount() != null ? form.getGearCount() : 4);
        String clutch = form.getClutchType();
        motorbike.setClutchType(clutch == null || clutch.isBlank() ? "Ly hợp tự động" : clutch.trim());
        return motorbike;
    }
}
