package com.motoshop.pattern.creational.factory;

import com.motoshop.dto.VehicleForm;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.Scooter;
import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.enums.VehicleType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern Factory Method ({@link VehicleCreatorRegistry}, {@link MotorbikeCreator}, {@link ScooterCreator}).
 */
class VehicleFactoryMethodTest {

    private final VehicleCreatorRegistry registry = new VehicleCreatorRegistry();

    @Test
    void createsMotorbikeWithMotorbikeSpecificAttributes() {
        VehicleForm form = new VehicleForm();
        form.setName("Honda Winner X");
        form.setVehicleType(VehicleType.MOTORBIKE);
        form.setBasePrice(new BigDecimal("46000000"));
        form.setEngineCc(150);
        form.setGearCount(6);
        form.setClutchType("Côn tay");

        Vehicle created = registry.createVehicle(form);

        assertInstanceOf(Motorbike.class, created);
        Motorbike motorbike = (Motorbike) created;
        assertEquals(VehicleType.MOTORBIKE, motorbike.getVehicleType());
        assertEquals(6, motorbike.getGearCount());
        assertEquals("Côn tay", motorbike.getClutchType());
        assertEquals("/img/placeholder-moto.svg", motorbike.getImageUrl());
    }

    @Test
    void createsScooterWithScooterSpecificAttributes() {
        VehicleForm form = new VehicleForm();
        form.setName("Honda SH 160i");
        form.setVehicleType(VehicleType.SCOOTER);
        form.setBasePrice(new BigDecimal("96000000"));
        form.setEngineCc(160);
        form.setTrunkCapacity(28.0);
        form.setSmartKey(true);

        Vehicle created = registry.createVehicle(form);

        assertInstanceOf(Scooter.class, created);
        Scooter scooter = (Scooter) created;
        assertEquals(VehicleType.SCOOTER, scooter.getVehicleType());
        assertEquals(28.0, scooter.getTrunkCapacity());
        assertTrue(Boolean.TRUE.equals(scooter.getSmartKey()));
        assertEquals("/img/placeholder-scooter.svg", scooter.getImageUrl());
    }

    @Test
    void throwsExceptionForNullOrUnsupportedVehicleType() {
        VehicleForm form = new VehicleForm();
        form.setName("Xe lạ");
        form.setVehicleType(null);

        assertThrows(IllegalArgumentException.class, () -> registry.createVehicle(form));
        assertThrows(IllegalArgumentException.class, () -> registry.getCreator("ELECTRIC"));
        assertThrows(IllegalArgumentException.class, () -> registry.getCreator((VehicleType) null));
    }
}
