package com.motoshop.repository;

import com.motoshop.model.entity.AdminActionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdminActionLogRepository extends JpaRepository<AdminActionLog, Long> {
    List<AdminActionLog> findAllByOrderByExecutedAtDesc();
}
