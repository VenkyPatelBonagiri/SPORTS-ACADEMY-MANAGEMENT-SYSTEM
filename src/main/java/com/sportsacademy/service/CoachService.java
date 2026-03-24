package com.sportsacademy.service;

import com.sportsacademy.exception.ResourceNotFoundException;
import com.sportsacademy.model.Coach;
import com.sportsacademy.model.Coach.CoachStatus;
import com.sportsacademy.repository.CoachRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service layer for Coach business logic.
 */
@Service
@RequiredArgsConstructor
public class CoachService {

    private final CoachRepository coachRepository;

    // ─── CREATE ────────────────────────────────────────────────────────────
    public Coach createCoach(Coach coach) {
        if (coachRepository.existsByEmail(coach.getEmail())) {
            throw new IllegalArgumentException(
                "A coach with email '" + coach.getEmail() + "' already exists.");
        }
        return coachRepository.save(coach);
    }

    // ─── READ ALL ──────────────────────────────────────────────────────────
    public List<Coach> getAllCoaches() {
        return coachRepository.findAll();
    }

    // ─── READ BY ID ────────────────────────────────────────────────────────
    public Coach getCoachById(Long id) {
        return coachRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Coach not found with id: " + id));
    }

    // ─── READ BY STATUS ────────────────────────────────────────────────────
    public List<Coach> getCoachesByStatus(CoachStatus status) {
        return coachRepository.findByStatus(status);
    }

    // ─── READ BY SPECIALIZATION ────────────────────────────────────────────
    public List<Coach> getCoachesBySpecialization(String specialization) {
        return coachRepository.findBySpecializationContainingIgnoreCase(specialization);
    }

    // ─── UPDATE ────────────────────────────────────────────────────────────
    public Coach updateCoach(Long id, Coach updatedCoach) {
        Coach existing = getCoachById(id);

        if (!existing.getEmail().equals(updatedCoach.getEmail())
                && coachRepository.existsByEmail(updatedCoach.getEmail())) {
            throw new IllegalArgumentException(
                "Email '" + updatedCoach.getEmail() + "' is already in use.");
        }

        existing.setFirstName(updatedCoach.getFirstName());
        existing.setLastName(updatedCoach.getLastName());
        existing.setEmail(updatedCoach.getEmail());
        existing.setPhone(updatedCoach.getPhone());
        existing.setSpecialization(updatedCoach.getSpecialization());
        existing.setExperienceYears(updatedCoach.getExperienceYears());
        existing.setQualification(updatedCoach.getQualification());
        existing.setBio(updatedCoach.getBio());
        existing.setSalary(updatedCoach.getSalary());
        existing.setStatus(updatedCoach.getStatus());

        return coachRepository.save(existing);
    }

    // ─── DELETE ────────────────────────────────────────────────────────────
    public void deleteCoach(Long id) {
        if (!coachRepository.existsById(id)) {
            throw new ResourceNotFoundException("Coach not found with id: " + id);
        }
        coachRepository.deleteById(id);
    }
}
