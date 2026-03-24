package com.sportsacademy.controller;

import com.sportsacademy.model.Enrollment;
import com.sportsacademy.model.Enrollment.EnrollmentStatus;
import com.sportsacademy.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST Controller for Enrollment management.
 * Base URL: /api/enrollments
 */
@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    /**
     * POST /api/enrollments?studentId=1&sportId=2&coachId=3
     * Enroll a student into a sport program.
     */
    @PostMapping
    public ResponseEntity<Enrollment> createEnrollment(
            @RequestParam Long studentId,
            @RequestParam Long sportId,
            @RequestParam(required = false) Long coachId,
            @Valid @RequestBody Enrollment enrollment) {
        return new ResponseEntity<>(
            enrollmentService.createEnrollment(studentId, sportId, coachId, enrollment),
            HttpStatus.CREATED);
    }

    // ─── GET /api/enrollments ────────────────────────── READ ALL ───────────
    @GetMapping
    public ResponseEntity<List<Enrollment>> getAllEnrollments() {
        return ResponseEntity.ok(enrollmentService.getAllEnrollments());
    }

    // ─── GET /api/enrollments/{id} ──────────────────── READ BY ID ─────────
//    @GetMapping("/{id}")
//    public ResponseEntity<Enrollment> getEnrollmentById(@PathVariable Long id) {
//        return ResponseEntity.ok(enrollmentService.getEnrollmentById(id));
//    }

    // ─── GET /api/enrollments/student/{studentId} ─── BY STUDENT ───────────
//    @GetMapping("/student/{studentId}")
//    public ResponseEntity<List<Enrollment>> getByStudent(@PathVariable Long studentId) {
//        return ResponseEntity.ok(enrollmentService.getEnrollmentsByStudent(studentId));
//    }

    // ─── GET /api/enrollments/sport/{sportId} ──────── BY SPORT ────────────
//    @GetMapping("/sport/{sportId}")
//    public ResponseEntity<List<Enrollment>> getBySport(@PathVariable Long sportId) {
//        return ResponseEntity.ok(enrollmentService.getEnrollmentsBySport(sportId));
//    }

    // ─── PUT /api/enrollments/{id} ──────────────────── UPDATE ─────────────
    @PutMapping("/{id}")
    public ResponseEntity<Enrollment> updateEnrollment(@PathVariable Long id,
                                                       @Valid @RequestBody Enrollment enrollment) {
        return ResponseEntity.ok(enrollmentService.updateEnrollment(id, enrollment));
    }

    // ─── DELETE /api/enrollments/{id} ───────────────── DELETE ─────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEnrollment(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.ok("Enrollment with id " + id + " deleted successfully.");
    }
}
