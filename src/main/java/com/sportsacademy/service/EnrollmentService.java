package com.sportsacademy.service;

import com.sportsacademy.exception.ResourceNotFoundException;
import com.sportsacademy.model.Enrollment;
import com.sportsacademy.model.Enrollment.EnrollmentStatus;
import com.sportsacademy.model.Student;
import com.sportsacademy.model.Sport;
import com.sportsacademy.model.Coach;
import com.sportsacademy.repository.EnrollmentRepository;
import com.sportsacademy.repository.StudentRepository;
import com.sportsacademy.repository.SportRepository;
import com.sportsacademy.repository.CoachRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service layer for Enrollment business logic.
 */
@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final SportRepository sportRepository;
    private final CoachRepository coachRepository;

    // ─── CREATE ────────────────────────────────────────────────────────────
    public Enrollment createEnrollment(Long studentId, Long sportId, Long coachId,
                                       Enrollment enrollment) {
        // Validate student
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Student not found with id: " + studentId));

        // Validate sport
        Sport sport = sportRepository.findById(sportId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Sport not found with id: " + sportId));

        // Check duplicate enrollment
        if (enrollmentRepository.existsByStudentIdAndSportId(studentId, sportId)) {
            throw new IllegalArgumentException(
                "Student is already enrolled in this sport.");
        }

        // Set optional coach
        if (coachId != null) {
            Coach coach = coachRepository.findById(coachId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Coach not found with id: " + coachId));
            enrollment.setCoach(coach);
        }

        enrollment.setStudent(student);
        enrollment.setSport(sport);
        return enrollmentRepository.save(enrollment);
    }

    // ─── READ ALL ──────────────────────────────────────────────────────────
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    // ─── READ BY ID ────────────────────────────────────────────────────────
    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Enrollment not found with id: " + id));
    }

    // ─── READ BY STUDENT ──────────────────────────────────────────────────
    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    // ─── READ BY SPORT ────────────────────────────────────────────────────
    public List<Enrollment> getEnrollmentsBySport(Long sportId) {
        return enrollmentRepository.findBySportId(sportId);
    }

    // ─── UPDATE ────────────────────────────────────────────────────────────
    public Enrollment updateEnrollment(Long id, Enrollment updatedEnrollment) {
        Enrollment existing = getEnrollmentById(id);
        existing.setEnrollmentDate(updatedEnrollment.getEnrollmentDate());
        existing.setEndDate(updatedEnrollment.getEndDate());
        existing.setStatus(updatedEnrollment.getStatus());
        existing.setRemarks(updatedEnrollment.getRemarks());
        return enrollmentRepository.save(existing);
    }

    // ─── DELETE ────────────────────────────────────────────────────────────
    public void deleteEnrollment(Long id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Enrollment not found with id: " + id);
        }
        enrollmentRepository.deleteById(id);
    }
}
