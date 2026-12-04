package com.motoshop.repository;

import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {
    List<Vehicle> findByStatus(VehicleStatus status);
    boolean existsByCategoryId(Long categoryId);
    long countByStatus(VehicleStatus status);
    long countByVehicleTypeAndStatus(VehicleType vehicleType, VehicleStatus status);

    @Query("SELECT v.category.id, COUNT(v.id) FROM Vehicle v WHERE v.status = :status GROUP BY v.category.id")
    List<Object[]> countGroupedByCategoryAndStatus(VehicleStatus status);
}
