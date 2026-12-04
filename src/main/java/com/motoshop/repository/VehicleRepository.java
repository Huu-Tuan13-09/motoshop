package com.motoshop.repository;

import com.motoshop.model.entity.Vehicle;
import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {
    @EntityGraph(attributePaths = {"brand", "category", "variants"})
    List<Vehicle> findByStatus(VehicleStatus status);

    @EntityGraph(attributePaths = {"brand", "category", "variants"})
    Optional<Vehicle> findWithDetailsById(Long id);

    @Query("SELECT v.id FROM Vehicle v WHERE (:cursor IS NULL OR v.id < :cursor) ORDER BY v.id DESC")
    List<Long> findAdminCursorIds(@Param("cursor") Long cursor, Pageable pageable);

    @EntityGraph(attributePaths = {"brand", "category", "variants"})
    List<Vehicle> findAllByIdInOrderByIdDesc(List<Long> ids);

    boolean existsByCategoryId(Long categoryId);
    long countByStatus(VehicleStatus status);
    long countByVehicleTypeAndStatus(VehicleType vehicleType, VehicleStatus status);

    @Query("SELECT v.category.id, COUNT(v.id) FROM Vehicle v WHERE v.status = :status GROUP BY v.category.id")
    List<Object[]> countGroupedByCategoryAndStatus(VehicleStatus status);
}
