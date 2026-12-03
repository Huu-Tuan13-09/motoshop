package com.motoshop.repository;

import com.motoshop.model.entity.VehicleVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface VehicleVariantRepository extends JpaRepository<VehicleVariant, Long> {
    List<VehicleVariant> findByVehicleId(Long vehicleId);
    Optional<VehicleVariant> findBySku(String sku);
    boolean existsBySku(String sku);
    List<VehicleVariant> findByStockQtyLessThanEqual(Integer threshold);

    @Query("SELECT DISTINCT vv.colorName FROM VehicleVariant vv ORDER BY vv.colorName ASC")
    List<String> findDistinctColorNames();
}
