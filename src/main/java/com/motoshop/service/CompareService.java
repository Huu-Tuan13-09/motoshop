package com.motoshop.service;

import com.motoshop.dto.VehicleDetailDto;
import java.util.List;

/**
 * Nghiep vu so sanh toi da 3 mau xe.
 */
public interface CompareService {

    int MAX_COMPARE_COUNT = 3;

    List<Long> addVehicle(List<Long> currentIds, Long vehicleId);

    List<Long> removeVehicle(List<Long> currentIds, Long vehicleId);

    List<VehicleDetailDto> getComparisonList(List<Long> ids);
}
