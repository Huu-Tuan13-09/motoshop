package com.motoshop.repository;

import com.motoshop.model.entity.VehicleVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VehicleVariantRepository extends JpaRepository<VehicleVariant, Long> {
    List<VehicleVariant> findByVehicleId(Long vehicleId);
    Optional<VehicleVariant> findBySku(String sku);
    List<VehicleVariant> findByStockQtyLessThanEqual(Integer threshold);
}
