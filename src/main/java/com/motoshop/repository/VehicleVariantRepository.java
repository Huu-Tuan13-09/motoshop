package com.motoshop.repository;

import com.motoshop.model.entity.VehicleVariant;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface VehicleVariantRepository extends JpaRepository<VehicleVariant, Long> {
    List<VehicleVariant> findByVehicleId(Long vehicleId);
    Optional<VehicleVariant> findBySku(String sku);
    boolean existsBySku(String sku);
    List<VehicleVariant> findByStockQtyLessThanEqual(Integer threshold);

    @EntityGraph(attributePaths = {"vehicle", "vehicle.brand"})
    @Query("SELECT vv FROM VehicleVariant vv JOIN vv.vehicle v WHERE v.deleted = false AND (:cursor IS NULL OR vv.id < :cursor) ORDER BY vv.id DESC")
    List<VehicleVariant> findCursorWithVehicle(@Param("cursor") Long cursor, Pageable pageable);

    @EntityGraph(attributePaths = {"vehicle", "vehicle.brand"})
    @Query("SELECT vv FROM VehicleVariant vv JOIN vv.vehicle v WHERE v.deleted = false ORDER BY vv.stockQty ASC, vv.id ASC")
    List<VehicleVariant> findAllWithVehicleForReport();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT vv FROM VehicleVariant vv WHERE vv.id = :id")
    Optional<VehicleVariant> findByIdForUpdate(@Param("id") Long id);

    /**
     * Tru ton kho nguyen tu (Atomic SQL Update) ngan chan race condition ban qua ton kho.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE VehicleVariant vv SET vv.stockQty = vv.stockQty - :qty, vv.version = vv.version + 1 WHERE vv.id = :id AND vv.stockQty >= :qty")
    int decrementStockAtomically(@Param("id") Long id, @Param("qty") int qty);

    /**
     * Hoan tra ton kho nguyen tu khi huy don hang.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE VehicleVariant vv SET vv.stockQty = vv.stockQty + :qty, vv.version = vv.version + 1 WHERE vv.id = :id")
    int incrementStockAtomically(@Param("id") Long id, @Param("qty") int qty);

    @Query("SELECT DISTINCT vv.colorName FROM VehicleVariant vv JOIN vv.vehicle v WHERE v.deleted = false ORDER BY vv.colorName ASC")
    List<String> findDistinctColorNames();
}
