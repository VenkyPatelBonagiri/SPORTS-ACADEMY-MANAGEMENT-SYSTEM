package com.sportsacademy.repository;

import com.sportsacademy.model.Coach;
import com.sportsacademy.model.Coach.CoachStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Coach CRUD and custom queries.
 */
@Repository
public interface CoachRepository extends JpaRepository<Coach, Long> {

    Optional<Coach> findByEmail(String email);

    List<Coach> findByStatus(CoachStatus status);

    List<Coach> findBySpecializationContainingIgnoreCase(String specialization);

    boolean existsByEmail(String email);
}
