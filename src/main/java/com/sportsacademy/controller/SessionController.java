package com.sportsacademy.controller;

import com.sportsacademy.model.Session;
import com.sportsacademy.service.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for Training Session management.
 * Base URL: /api/sessions
 */
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    /**
     * POST /api/sessions?sportId=1&coachId=2
     * Schedule a new training session.
     */
    @PostMapping
    public ResponseEntity<Session> createSession(
            @RequestParam Long sportId,
            @RequestParam Long coachId,
            @Valid @RequestBody Session session) {
        return new ResponseEntity<>(
            sessionService.createSession(sportId, coachId, session),
            HttpStatus.CREATED);
    }

    // ─── GET /api/sessions ──────────────────────────── READ ALL ───────────
    @GetMapping
    public ResponseEntity<List<Session>> getAllSessions() {
        return ResponseEntity.ok(sessionService.getAllSessions());
    }

    // ─── GET /api/sessions/{id} ─────────────────────── READ BY ID ─────────
//    @GetMapping("/{id}")
//    public ResponseEntity<Session> getSessionById(@PathVariable Long id) {
//        return ResponseEntity.ok(sessionService.getSessionById(id));
//    }

    // ─── GET /api/sessions/sport/{sportId} ─────────── BY SPORT ────────────
//    @GetMapping("/sport/{sportId}")
//    public ResponseEntity<List<Session>> getSessionsBySport(@PathVariable Long sportId) {
//        return ResponseEntity.ok(sessionService.getSessionsBySport(sportId));
//    }

    // ─── GET /api/sessions/coach/{coachId} ─────────── BY COACH ────────────
//    @GetMapping("/coach/{coachId}")
//    public ResponseEntity<List<Session>> getSessionsByCoach(@PathVariable Long coachId) {
//        return ResponseEntity.ok(sessionService.getSessionsByCoach(coachId));
//    }

    /**
     * GET /api/sessions/range?start=2026-03-01&end=2026-03-31
     * Get sessions within a date range.
     */
//    @GetMapping("/range")
//    public ResponseEntity<List<Session>> getSessionsByDateRange(
//            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
//            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
//        return ResponseEntity.ok(sessionService.getSessionsByDateRange(start, end));
//    }

    // ─── PUT /api/sessions/{id} ─────────────────────── UPDATE ─────────────
    @PutMapping("/{id}")
    public ResponseEntity<Session> updateSession(@PathVariable Long id,
                                                 @Valid @RequestBody Session session) {
        return ResponseEntity.ok(sessionService.updateSession(id, session));
    }

    // ─── DELETE /api/sessions/{id} ──────────────────── DELETE ─────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSession(@PathVariable Long id) {
        sessionService.deleteSession(id);
        return ResponseEntity.ok("Session with id " + id + " deleted successfully.");
    }
}
