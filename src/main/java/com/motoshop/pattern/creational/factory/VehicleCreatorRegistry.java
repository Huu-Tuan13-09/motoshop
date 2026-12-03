package com.motoshop.pattern.creational.factory;

import com.motoshop.dto.VehicleForm;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.enums.VehicleType;
import java.util.EnumMap;
import java.util.Map;

/**
 * Dang ky va chon {@link VehicleCreator} phu hop theo {@link VehicleType}.
 */
public class VehicleCreatorRegistry {

    private final Map<VehicleType, VehicleCreator> creators = new EnumMap<>(VehicleType.class);

    public VehicleCreatorRegistry() {
        creators.put(VehicleType.MOTORBIKE, new MotorbikeCreator());
        creators.put(VehicleType.SCOOTER, new ScooterCreator());
    }

    public VehicleCreator getCreator(VehicleType vehicleType) {
        if (vehicleType == null || !creators.containsKey(vehicleType)) {
            throw new IllegalArgumentException("Loại xe không được hỗ trợ: " + vehicleType);
        }
        return creators.get(vehicleType);
    }

    public VehicleCreator getCreator(String rawVehicleType) {
        if (rawVehicleType == null || rawVehicleType.isBlank()) {
            throw new IllegalArgumentException("Loại xe không được để trống");
        }
        try {
            return getCreator(VehicleType.valueOf(rawVehicleType.trim().toUpperCase()));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Loại xe không được hỗ trợ: " + rawVehicleType, ex);
        }
    }

    public Vehicle createVehicle(VehicleForm form) {
        if (form == null) {
            throw new IllegalArgumentException("Dữ liệu xe không được rỗng");
        }
        return getCreator(form.getVehicleType()).createVehicle(form);
    }
}
