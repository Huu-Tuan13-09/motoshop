package com.motoshop.repository;

import com.motoshop.model.entity.AdminActionLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AdminActionLogRepository extends JpaRepository<AdminActionLog, Long> {
    @EntityGraph(attributePaths = {"admin"})
    List<AdminActionLog> findAllByOrderByExecutedAtDesc();

    @EntityGraph(attributePaths = {"admin"})
    List<AdminActionLog> findAllByOrderByExecutedAtDescIdDesc();

    @EntityGraph(attributePaths = {"admin"})
    @Query("SELECT l FROM AdminActionLog l WHERE (:cursor IS NULL OR l.id < :cursor) ORDER BY l.id DESC")
    List<AdminActionLog> findCursorWithAdmin(@Param("cursor") Long cursor, Pageable pageable);

    Optional<AdminActionLog> findFirstByUndoneFalseOrderByExecutedAtDescIdDesc();
}
