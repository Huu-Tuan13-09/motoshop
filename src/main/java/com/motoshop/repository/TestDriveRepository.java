package com.motoshop.repository;

import com.motoshop.model.entity.TestDrive;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface TestDriveRepository extends JpaRepository<TestDrive, Long> {
    @EntityGraph(attributePaths = {"user", "vehicle"})
    List<TestDrive> findByUserIdOrderByScheduledAtDesc(Long userId);

    @EntityGraph(attributePaths = {"user", "vehicle"})
    List<TestDrive> findAllByOrderByScheduledAtDesc();

    @EntityGraph(attributePaths = {"user", "vehicle"})
    @Query("SELECT td FROM TestDrive td WHERE td.user.id = :userId AND (:cursor IS NULL OR td.id < :cursor) ORDER BY td.id DESC")
    List<TestDrive> findCursorByUserId(@Param("userId") Long userId, @Param("cursor") Long cursor, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "vehicle"})
    @Query("SELECT td FROM TestDrive td WHERE (:cursor IS NULL OR td.id < :cursor) ORDER BY td.id DESC")
    List<TestDrive> findAllCursor(@Param("cursor") Long cursor, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "vehicle"})
    Optional<TestDrive> findWithDetailsById(Long id);
}
