package com.motoshop.pattern.creational.prototype;

import com.motoshop.model.entity.Brand;
import com.motoshop.model.entity.Category;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.Scooter;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.VehicleStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern Prototype ({@link VehiclePrototype}, {@link Motorbike#copy()}, {@link Scooter#copy()}).
 */
class VehiclePrototypeTest {

    @Test
    void copyMotorbikeCreatesDeepIndependentDraftClone() {
        Motorbike original = new Motorbike();
        original.setId(10L);
        original.setName("Honda Winner X");
        original.setBasePrice(new BigDecimal("46000000"));
        original.setEngineCc(150);
        original.setStatus(VehicleStatus.ACTIVE);
        original.setGearCount(6);
        original.setClutchType("Côn tay");
        original.setBrand(new Brand());
        original.setCategory(new Category());

        VehicleVariant v1 = new VehicleVariant();
        v1.setId(101L);
        v1.setVehicle(original);
        v1.setColorName("Đỏ Đen");
        v1.setColorHex("#dc2626");
        v1.setPriceAdjustment(BigDecimal.ZERO);
        v1.setStockQty(5);
        v1.setSku("WIN-RED");

        VehicleVariant v2 = new VehicleVariant();
        v2.setId(102L);
        v2.setVehicle(original);
        v2.setColorName("Đen Nhám");
        v2.setColorHex("#111827");
        v2.setPriceAdjustment(new BigDecimal("1000000"));
        v2.setStockQty(3);
        v2.setSku("WIN-BLK");

        original.getVariants().add(v1);
        original.getVariants().add(v2);

        Motorbike clone = original.copy();

        assertNotSame(original, clone);
        assertNull(clone.getId());
        assertEquals("Honda Winner X (bản sao)", clone.getName());
        assertEquals(VehicleStatus.DRAFT, clone.getStatus());
        assertEquals(6, clone.getGearCount());
        assertEquals("Côn tay", clone.getClutchType());
        assertEquals(2, clone.getVariants().size());

        VehicleVariant clonedV1 = clone.getVariants().get(0);
        assertNotSame(v1, clonedV1);
        assertNull(clonedV1.getId());
        assertSame(clone, clonedV1.getVehicle());
        assertEquals("WIN-RED-COPY", clonedV1.getSku());

        // Sua ban sao khong duoc lam thay doi ban goc
        clone.setName("Honda Winner X Special");
        clone.setBasePrice(new BigDecimal("50000000"));
        clone.setGearCount(5);
        clonedV1.setColorName("Vàng Đen");
        clonedV1.setStockQty(99);
        clone.getVariants().remove(1);

        assertEquals(10L, original.getId());
        assertEquals("Honda Winner X", original.getName());
        assertEquals(new BigDecimal("46000000"), original.getBasePrice());
        assertEquals(VehicleStatus.ACTIVE, original.getStatus());
        assertEquals(6, original.getGearCount());
        assertEquals(2, original.getVariants().size());
        assertEquals("Đỏ Đen", original.getVariants().get(0).getColorName());
        assertEquals(5, original.getVariants().get(0).getStockQty());
    }

    @Test
    void copyScooterPreservesScooterAttributesAsDraft() {
        Scooter original = new Scooter();
        original.setId(20L);
        original.setName("Honda SH 160i");
        original.setBasePrice(new BigDecimal("96000000"));
        original.setStatus(VehicleStatus.ACTIVE);
        original.setTrunkCapacity(28.0);
        original.setSmartKey(true);

        Scooter clone = original.copy();

        assertNotSame(original, clone);
        assertNull(clone.getId());
        assertEquals("Honda SH 160i (bản sao)", clone.getName());
        assertEquals(VehicleStatus.DRAFT, clone.getStatus());
        assertEquals(28.0, clone.getTrunkCapacity());
        assertTrue(Boolean.TRUE.equals(clone.getSmartKey()));

        clone.setSmartKey(false);
        assertTrue(Boolean.TRUE.equals(original.getSmartKey()));
    }
}
