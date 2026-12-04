package com.motoshop.service.impl;

import com.motoshop.dto.VehicleDetailDto;
import com.motoshop.service.CompareService;
import com.motoshop.service.VehicleCatalogService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Cai dat nghiep vu so sanh toi da 3 xe.
 */
@Service
public class CompareServiceImpl implements CompareService {

    private final VehicleCatalogService vehicleCatalogService;

    public CompareServiceImpl(VehicleCatalogService vehicleCatalogService) {
        this.vehicleCatalogService = vehicleCatalogService;
    }

    @Override
    public List<Long> addVehicle(List<Long> currentIds, Long vehicleId) {
        // Kiem tra xe ton tai va dang ACTIVE
        vehicleCatalogService.getVehicleDetail(vehicleId);

        List<Long> updated = currentIds == null ? new ArrayList<>() : new ArrayList<>(currentIds);
        if (updated.contains(vehicleId)) {
            return updated;
        }
        if (updated.size() >= MAX_COMPARE_COUNT) {
            throw new IllegalStateException("Chỉ được so sánh tối đa " + MAX_COMPARE_COUNT + " xe cùng lúc.");
        }
        updated.add(vehicleId);
        return updated;
    }

    @Override
    public List<Long> removeVehicle(List<Long> currentIds, Long vehicleId) {
        if (currentIds == null) {
            return new ArrayList<>();
        }
        return currentIds.stream()
                .filter(id -> !id.equals(vehicleId))
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    @Override
    public List<VehicleDetailDto> getComparisonList(List<Long> ids) {
        return vehicleCatalogService.getVehiclesForComparison(ids);
    }
}
