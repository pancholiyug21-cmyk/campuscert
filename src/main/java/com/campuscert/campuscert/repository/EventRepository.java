package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.Event;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.domain.Sort;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("SELECT e FROM Event e JOIN FETCH e.club WHERE e.status = :status ORDER BY e.startAt")
    List<Event> findByStatusWithClub(@Param("status") String status);

    @Query("SELECT e FROM Event e JOIN FETCH e.club ORDER BY e.startAt")
    List<Event> findAllWithClub();

    @Query("SELECT e FROM Event e JOIN FETCH e.club c WHERE c.coordinator.email = :email ORDER BY e.startAt")
    List<Event> findAllForCoordinator(@Param("email") String email);

    @Query("SELECT e FROM Event e JOIN FETCH e.club c JOIN FETCH c.coordinator WHERE e.id = :id")
    Optional<Event> findByIdWithClub(@Param("id") Long id);

    // Locks the event's row until the transaction ends (prevents overbooking)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);
    long countByStatus(String status);

    // Projection: one row of numbers per event
    interface EventStats {
        Long getId();
        String getTitle();
        String getClubName();
        LocalDateTime getStartAt();
        Integer getSeatLimit();
        Long getRegistered();
        Long getAttended();
        Long getCertificates();
    }

    // For every published event: how many registered, attended, and got certificates
    @Query("""
           SELECT e.id AS id, e.title AS title, c.name AS clubName,
                  e.startAt AS startAt, e.seatLimit AS seatLimit,
                  (SELECT COUNT(r)  FROM Registration r WHERE r.event = e)               AS registered,
                  (SELECT COUNT(a)  FROM Attendance a   WHERE a.registration.event = e)  AS attended,
                  (SELECT COUNT(ce) FROM Certificate ce WHERE ce.registration.event = e) AS certificates
           FROM Event e JOIN e.club c
           WHERE e.status = 'published'
           ORDER BY e.startAt DESC
           """)
    List<EventStats> findEventStats();
    // Published events between two dates, optionally filtered by category and search text.
    // An empty string ('') means "no filter".
    @Query("""
           SELECT e FROM Event e JOIN FETCH e.club c
           WHERE e.status = 'published'
             AND e.startAt >= :from AND e.startAt < :to
             AND (:category = '' OR e.category = :category)
             AND (:q = '' OR LOWER(e.title) LIKE :q OR LOWER(c.name) LIKE :q OR LOWER(e.venue) LIKE :q)
           """)
    List<Event> searchPublished(@Param("from") LocalDateTime from,
                                @Param("to") LocalDateTime to,
                                @Param("category") String category,
                                @Param("q") String q,
                                Sort sort);
    // Does this club have at least one event? (follows event.club.id)
    boolean existsByClub_Id(Long clubId);
}