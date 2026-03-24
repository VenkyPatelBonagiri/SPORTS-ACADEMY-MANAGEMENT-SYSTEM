package com.sportsacademy.repository;

import com.sportsacademy.model.Sport;
import com.sportsacademy.model.Sport.SportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Sport CRUD and custom queries.
 */
@Repository
public interface SportRepository extends JpaRepository<Sport, Long> {

    Optional<Sport> findByNameIgnoreCase(String name);

    List<Sport> findByStatus(SportStatus status);

    List<Sport> findByCategory(String category);

    boolean existsByNameIgnoreCase(String name);
}
