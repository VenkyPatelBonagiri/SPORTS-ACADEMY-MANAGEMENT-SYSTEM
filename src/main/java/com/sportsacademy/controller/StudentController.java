package com.sportsacademy.controller;

import com.sportsacademy.model.Student;
import com.sportsacademy.model.Student.StudentStatus;
import com.sportsacademy.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST Controller for Student management.
 * Base URL: /api/students
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    // ─── POST /api/students ─────────────────────────── CREATE ─────────────
    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        return new ResponseEntity<>(studentService.createStudent(student), HttpStatus.CREATED);
    }

    // ─── GET /api/students ──────────────────────────── READ ALL ───────────
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    // ─── GET /api/students/{id} ─────────────────────── READ BY ID ─────────
//    @GetMapping("/{id}")
//    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
//        return ResponseEntity.ok(studentService.getStudentById(id));
//    }

    // ─── GET /api/students/email/{email} ────────────── READ BY EMAIL ───────
//    @GetMapping("/email/{email}")
//    public ResponseEntity<Student> getStudentByEmail(@PathVariable String email) {
//        return ResponseEntity.ok(studentService.getStudentByEmail(email));
//    }

    // ─── GET /api/students/status/{status} ─────────── READ BY STATUS ───────
//    @GetMapping("/status/{status}")
//    public ResponseEntity<List<Student>> getByStatus(@PathVariable StudentStatus status) {
//        return ResponseEntity.ok(studentService.getStudentsByStatus(status));
//    }

    // ─── PUT /api/students/{id} ─────────────────────── UPDATE ─────────────
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id,
                                                 @Valid @RequestBody Student student) {
        return ResponseEntity.ok(studentService.updateStudent(id, student));
    }

    // ─── DELETE /api/students/{id} ──────────────────── DELETE ─────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok("Student with id " + id + " deleted successfully.");
    }
}
