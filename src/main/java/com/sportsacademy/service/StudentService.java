package com.sportsacademy.service;

import com.sportsacademy.exception.ResourceNotFoundException;
import com.sportsacademy.model.Student;
import com.sportsacademy.model.Student.StudentStatus;
import com.sportsacademy.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service layer for Student business logic.
 */
@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    // ─── CREATE ────────────────────────────────────────────────────────────
    public Student createStudent(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException(
                "A student with email '" + student.getEmail() + "' already exists.");
        }
        return studentRepository.save(student);
    }

    // ─── READ ALL ──────────────────────────────────────────────────────────
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // ─── READ BY ID ────────────────────────────────────────────────────────
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    // ─── READ BY EMAIL ─────────────────────────────────────────────────────
    public Student getStudentByEmail(String email) {
        return studentRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Student not found with email: " + email));
    }

    // ─── READ BY STATUS ────────────────────────────────────────────────────
    public List<Student> getStudentsByStatus(StudentStatus status) {
        return studentRepository.findByStatus(status);
    }

    // ─── UPDATE ────────────────────────────────────────────────────────────
    public Student updateStudent(Long id, Student updatedStudent) {
        Student existing = getStudentById(id);

        // Check email uniqueness only if changing email
        if (!existing.getEmail().equals(updatedStudent.getEmail())
                && studentRepository.existsByEmail(updatedStudent.getEmail())) {
            throw new IllegalArgumentException(
                "Email '" + updatedStudent.getEmail() + "' is already taken by another student.");
        }

        existing.setFirstName(updatedStudent.getFirstName());
        existing.setLastName(updatedStudent.getLastName());
        existing.setEmail(updatedStudent.getEmail());
        existing.setPhone(updatedStudent.getPhone());
        existing.setDateOfBirth(updatedStudent.getDateOfBirth());
        existing.setAddress(updatedStudent.getAddress());
        existing.setGender(updatedStudent.getGender());
        existing.setGuardianName(updatedStudent.getGuardianName());
        existing.setGuardianPhone(updatedStudent.getGuardianPhone());
        existing.setStatus(updatedStudent.getStatus());

        return studentRepository.save(existing);
    }

    // ─── DELETE ────────────────────────────────────────────────────────────
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }
}
