package com.sportsacademy.repository;

import com.sportsacademy.model.Enrollment;
import com.sportsacademy.model.Enrollment.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository for Enrollment CRUD and custom queries.
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByStudentId(Long studentId);

    List<Enrollment> findBySportId(Long sportId);

    List<Enrollment> findByCoachId(Long coachId);

    List<Enrollment> findByStatus(EnrollmentStatus status);

    boolean existsByStudentIdAndSportId(Long studentId, Long sportId);
}
