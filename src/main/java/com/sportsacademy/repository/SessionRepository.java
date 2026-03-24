package com.sportsacademy.repository;

import com.sportsacademy.model.Session;
import com.sportsacademy.model.Session.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository for Session CRUD and custom queries.
 */
@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    List<Session> findBySportId(Long sportId);

    List<Session> findByCoachId(Long coachId);

    List<Session> findByStatus(SessionStatus status);

    List<Session> findBySessionDate(LocalDate sessionDate);

    List<Session> findBySessionDateBetween(LocalDate start, LocalDate end);
}
