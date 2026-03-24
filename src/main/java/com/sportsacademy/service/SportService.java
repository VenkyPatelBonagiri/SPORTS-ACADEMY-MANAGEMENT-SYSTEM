package com.sportsacademy.service;

import com.sportsacademy.exception.ResourceNotFoundException;
import com.sportsacademy.model.Sport;
import com.sportsacademy.model.Sport.SportStatus;
import com.sportsacademy.repository.SportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service layer for Sport business logic.
 */
@Service
@RequiredArgsConstructor
public class SportService {

    private final SportRepository sportRepository;

    // ─── CREATE ────────────────────────────────────────────────────────────
    public Sport createSport(Sport sport) {
        if (sportRepository.existsByNameIgnoreCase(sport.getName())) {
            throw new IllegalArgumentException(
                "Sport '" + sport.getName() + "' already exists.");
        }
        return sportRepository.save(sport);
    }

    // ─── READ ALL ──────────────────────────────────────────────────────────
    public List<Sport> getAllSports() {
        return sportRepository.findAll();
    }

    // ─── READ BY ID ────────────────────────────────────────────────────────
    public Sport getSportById(Long id) {
        return sportRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Sport not found with id: " + id));
    }

    // ─── READ BY STATUS ────────────────────────────────────────────────────
    public List<Sport> getSportsByStatus(SportStatus status) {
        return sportRepository.findByStatus(status);
    }

    // ─── READ BY CATEGORY ─────────────────────────────────────────────────
    public List<Sport> getSportsByCategory(String category) {
        return sportRepository.findByCategory(category);
    }

    // ─── UPDATE ────────────────────────────────────────────────────────────
    public Sport updateSport(Long id, Sport updatedSport) {
        Sport existing = getSportById(id);

        if (!existing.getName().equalsIgnoreCase(updatedSport.getName())
                && sportRepository.existsByNameIgnoreCase(updatedSport.getName())) {
            throw new IllegalArgumentException(
                "Sport '" + updatedSport.getName() + "' already exists.");
        }

        existing.setName(updatedSport.getName());
        existing.setDescription(updatedSport.getDescription());
        existing.setCategory(updatedSport.getCategory());
        existing.setMaxStudents(updatedSport.getMaxStudents());
        existing.setMonthlyFee(updatedSport.getMonthlyFee());
        existing.setDurationWeeks(updatedSport.getDurationWeeks());
        existing.setVenue(updatedSport.getVenue());
        existing.setStatus(updatedSport.getStatus());

        return sportRepository.save(existing);
    }

    // ─── DELETE ────────────────────────────────────────────────────────────
    public void deleteSport(Long id) {
        if (!sportRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sport not found with id: " + id);
        }
        sportRepository.deleteById(id);
    }
}
