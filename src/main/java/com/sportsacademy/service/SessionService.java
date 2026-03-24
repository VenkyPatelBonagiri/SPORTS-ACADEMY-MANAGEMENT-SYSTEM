package com.sportsacademy.service;

import com.sportsacademy.exception.ResourceNotFoundException;
import com.sportsacademy.model.Coach;
import com.sportsacademy.model.Session;
import com.sportsacademy.model.Session.SessionStatus;
import com.sportsacademy.model.Sport;
import com.sportsacademy.repository.CoachRepository;
import com.sportsacademy.repository.SessionRepository;
import com.sportsacademy.repository.SportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for Session (Training Schedule) business logic.
 */
@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final SportRepository sportRepository;
    private final CoachRepository coachRepository;

    // ─── CREATE ────────────────────────────────────────────────────────────
    public Session createSession(Long sportId, Long coachId, Session session) {
        Sport sport = sportRepository.findById(sportId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Sport not found with id: " + sportId));

        Coach coach = coachRepository.findById(coachId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Coach not found with id: " + coachId));

        if (session.getEndTime().isBefore(session.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time.");
        }

        session.setSport(sport);
        session.setCoach(coach);
        return sessionRepository.save(session);
    }

    // ─── READ ALL ──────────────────────────────────────────────────────────
    public List<Session> getAllSessions() {
        return sessionRepository.findAll();
    }

    // ─── READ BY ID ────────────────────────────────────────────────────────
    public Session getSessionById(Long id) {
        return sessionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Session not found with id: " + id));
    }

    // ─── READ BY SPORT ────────────────────────────────────────────────────
    public List<Session> getSessionsBySport(Long sportId) {
        return sessionRepository.findBySportId(sportId);
    }

    // ─── READ BY COACH ────────────────────────────────────────────────────
    public List<Session> getSessionsByCoach(Long coachId) {
        return sessionRepository.findByCoachId(coachId);
    }

    // ─── READ BY DATE RANGE ───────────────────────────────────────────────
    public List<Session> getSessionsByDateRange(LocalDate start, LocalDate end) {
        return sessionRepository.findBySessionDateBetween(start, end);
    }

    // ─── UPDATE ────────────────────────────────────────────────────────────
    public Session updateSession(Long id, Session updatedSession) {
        Session existing = getSessionById(id);

        if (updatedSession.getEndTime().isBefore(updatedSession.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time.");
        }

        existing.setTitle(updatedSession.getTitle());
        existing.setSessionDate(updatedSession.getSessionDate());
        existing.setStartTime(updatedSession.getStartTime());
        existing.setEndTime(updatedSession.getEndTime());
        existing.setVenue(updatedSession.getVenue());
        existing.setNotes(updatedSession.getNotes());
        existing.setStatus(updatedSession.getStatus());

        return sessionRepository.save(existing);
    }

    // ─── DELETE ────────────────────────────────────────────────────────────
    public void deleteSession(Long id) {
        if (!sessionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Session not found with id: " + id);
        }
        sessionRepository.deleteById(id);
    }
}
