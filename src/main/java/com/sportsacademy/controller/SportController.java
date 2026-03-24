package com.sportsacademy.controller;

import com.sportsacademy.model.Sport;
import com.sportsacademy.model.Sport.SportStatus;
import com.sportsacademy.service.SportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST Controller for Sport management.
 * Base URL: /api/sports
 */
@RestController
@RequestMapping("/api/sports")
@RequiredArgsConstructor
public class SportController {

    private final SportService sportService;

    // ─── POST /api/sports ───────────────────────────── CREATE ─────────────
    @PostMapping
    public ResponseEntity<Sport> createSport(@Valid @RequestBody Sport sport) {
        return new ResponseEntity<>(sportService.createSport(sport), HttpStatus.CREATED);
    }

    // ─── GET /api/sports ────────────────────────────── READ ALL ───────────
    @GetMapping
    public ResponseEntity<List<Sport>> getAllSports() {
        return ResponseEntity.ok(sportService.getAllSports());
    }

    // ─── GET /api/sports/{id} ───────────────────────── READ BY ID ─────────
//    @GetMapping("/{id}")
//    public ResponseEntity<Sport> getSportById(@PathVariable Long id) {
//        return ResponseEntity.ok(sportService.getSportById(id));
//    }

    // ─── GET /api/sports/status/{status} ────────────── READ BY STATUS ──────
//    @GetMapping("/status/{status}")
//    public ResponseEntity<List<Sport>> getByStatus(@PathVariable SportStatus status) {
//        return ResponseEntity.ok(sportService.getSportsByStatus(status));
//    }

    // ─── GET /api/sports/category?name= ─────────────── FILTER BY CATEGORY ─
//    @GetMapping("/category")
//    public ResponseEntity<List<Sport>> getByCategory(@RequestParam String name) {
//        return ResponseEntity.ok(sportService.getSportsByCategory(name));
//    }

    // ─── PUT /api/sports/{id} ───────────────────────── UPDATE ─────────────
    @PutMapping("/{id}")
    public ResponseEntity<Sport> updateSport(@PathVariable Long id,
                                             @Valid @RequestBody Sport sport) {
        return ResponseEntity.ok(sportService.updateSport(id, sport));
    }

    // ─── DELETE /api/sports/{id} ────────────────────── DELETE ─────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSport(@PathVariable Long id) {
        sportService.deleteSport(id);
        return ResponseEntity.ok("Sport with id " + id + " deleted successfully.");
    }
}
