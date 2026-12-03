package com.motoshop.repository;

import com.motoshop.model.entity.TestDrive;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TestDriveRepository extends JpaRepository<TestDrive, Long> {
    List<TestDrive> findByUserIdOrderByScheduledAtDesc(Long userId);
    List<TestDrive> findAllByOrderByScheduledAtDesc();
}
