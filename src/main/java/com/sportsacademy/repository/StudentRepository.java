package com.sportsacademy.repository;

import com.sportsacademy.model.Student;
import com.sportsacademy.model.Student.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Student CRUD and custom queries.
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmail(String email);

    List<Student> findByStatus(StudentStatus status);

    List<Student> findByFirstNameContainingIgnoreCase(String firstName);

    boolean existsByEmail(String email);
}
