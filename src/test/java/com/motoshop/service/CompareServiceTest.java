package com.motoshop.service;

import com.motoshop.dto.VehicleDetailDto;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import com.motoshop.service.impl.CompareServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit test cho CompareServiceImpl (gioi han toi da 3 xe).
 */
@ExtendWith(MockitoExtension.class)
class CompareServiceTest {

    @Mock
    private VehicleCatalogService vehicleCatalogService;

    private CompareServiceImpl compareService;

    @BeforeEach
    void setUp() {
        compareService = new CompareServiceImpl(vehicleCatalogService);
    }

    @Test
    void allowsUpToThreeVehiclesAndRejectsFourth() {
        when(vehicleCatalogService.getVehicleDetail(anyLong())).thenAnswer(inv -> dummyDetail(inv.getArgument(0)));

        List<Long> ids = compareService.addVehicle(List.of(), 1L);
        ids = compareService.addVehicle(ids, 2L);
        ids = compareService.addVehicle(ids, 2L); // trung lap -> bo qua
        ids = compareService.addVehicle(ids, 3L);

        assertEquals(List.of(1L, 2L, 3L), ids);

        List<Long> current = ids;
        assertThrows(IllegalStateException.class, () -> compareService.addVehicle(current, 4L));
    }

    @Test
    void removeVehicleRemovesSpecifiedId() {
        List<Long> updated = compareService.removeVehicle(List.of(1L, 2L, 3L), 2L);
        assertEquals(List.of(1L, 3L), updated);
    }

    private VehicleDetailDto dummyDetail(Long id) {
        return new VehicleDetailDto(
                id, "Xe #" + id, VehicleType.MOTORBIKE, "Xe số",
                1L, "Honda", 1L, "Xe số phổ thông",
                new BigDecimal("20000000"), 110, "1.7L", 97, 769,
                "/img/placeholder-moto.svg", "Mo ta", VehicleStatus.ACTIVE,
                4, "Ly hợp tự động", null, null, List.of()
        );
    }
}
