package com.motoshop.repository;

import com.motoshop.model.entity.User;
import com.motoshop.model.enums.Role;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRole(Role role);

    @Query("SELECT u FROM User u WHERE (:cursor IS NULL OR u.id > :cursor) ORDER BY u.id ASC")
    List<User> findCursorAsc(@Param("cursor") Long cursor, Pageable pageable);
}
