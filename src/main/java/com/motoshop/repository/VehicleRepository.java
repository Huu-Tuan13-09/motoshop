package com.motoshop.repository;

import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByStatus(VehicleStatus status);
    long countByStatus(VehicleStatus status);
    long countByVehicleTypeAndStatus(VehicleType vehicleType, VehicleStatus status);
}
