package com.sportsacademy.controller;

import com.sportsacademy.model.Coach;
import com.sportsacademy.model.Coach.CoachStatus;
import com.sportsacademy.service.CoachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST Controller for Coach management.
 * Base URL: /api/coaches
 */
@RestController
@RequestMapping("/api/coaches")
@RequiredArgsConstructor
public class CoachController {

    private final CoachService coachService;

    // ─── POST /api/coaches ──────────────────────────── CREATE ─────────────
    @PostMapping
    public ResponseEntity<Coach> createCoach(@Valid @RequestBody Coach coach) {
        return new ResponseEntity<>(coachService.createCoach(coach), HttpStatus.CREATED);
    }

    // ─── GET /api/coaches ───────────────────────────── READ ALL ───────────
    @GetMapping
    public ResponseEntity<List<Coach>> getAllCoaches() {
        return ResponseEntity.ok(coachService.getAllCoaches());
    }

    // ─── GET /api/coaches/{id} ──────────────────────── READ BY ID ─────────
//    @GetMapping("/{id}")
//    public ResponseEntity<Coach> getCoachById(@PathVariable Long id) {
//        return ResponseEntity.ok(coachService.getCoachById(id));
//    }

    // ─── GET /api/coaches/status/{status} ───────────── READ BY STATUS ──────
//    @GetMapping("/status/{status}")
//    public ResponseEntity<List<Coach>> getByStatus(@PathVariable CoachStatus status) {
//        return ResponseEntity.ok(coachService.getCoachesByStatus(status));
//    }

    // ─── GET /api/coaches/specialization?q= ─────────── SEARCH ─────────────
//    @GetMapping("/specialization")
//    public ResponseEntity<List<Coach>> getBySpecialization(@RequestParam String q) {
//        return ResponseEntity.ok(coachService.getCoachesBySpecialization(q));
//    }

    // ─── PUT /api/coaches/{id} ──────────────────────── UPDATE ─────────────
    @PutMapping("/{id}")
    public ResponseEntity<Coach> updateCoach(@PathVariable Long id,
                                             @Valid @RequestBody Coach coach) {
        return ResponseEntity.ok(coachService.updateCoach(id, coach));
    }

    // ─── DELETE /api/coaches/{id} ───────────────────── DELETE ─────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCoach(@PathVariable Long id) {
        coachService.deleteCoach(id);
        return ResponseEntity.ok("Coach with id " + id + " deleted successfully.");
    }
}
