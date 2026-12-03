package com.motoshop.pattern.creational.factory;

import com.motoshop.dto.VehicleForm;
import com.motoshop.model.entity.Scooter;
import com.motoshop.model.entity.Vehicle;

/**
 * ConcreteCreator khoi tao doi tuong {@link Scooter} (xe tay ga).
 */
public class ScooterCreator extends VehicleCreator {

    @Override
    public Vehicle createVehicle(VehicleForm form) {
        Scooter scooter = new Scooter();
        populateCommonFields(scooter, form, "/img/placeholder-scooter.svg");
        scooter.setTrunkCapacity(form.getTrunkCapacity() != null ? form.getTrunkCapacity() : 18.0);
        scooter.setSmartKey(Boolean.TRUE.equals(form.getSmartKey()));
        return scooter;
    }
}
