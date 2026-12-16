package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    boolean existsByEventIdAndUserEmail(Long eventId, String email);

    Optional<Registration> findByEventIdAndUserEmail(Long eventId, String email);

    // "My passes": registrations + events + clubs in one query
    @Query("""
           SELECT r FROM Registration r
           JOIN FETCH r.event e JOIN FETCH e.club
           WHERE r.user.email = :email
           ORDER BY e.startAt
           """)
    List<Registration> findAllForUser(@Param("email") String email);

    // One pass with everything it shows
    @Query("""
           SELECT r FROM Registration r
           JOIN FETCH r.event e JOIN FETCH e.club JOIN FETCH r.user
           WHERE r.id = :id
           """)
    Optional<Registration> findByIdWithDetails(@Param("id") Long id);

    // Find a pass by its full secret token (what the QR contains)
    @Query("SELECT r FROM Registration r JOIN FETCH r.user JOIN FETCH r.event WHERE r.qrToken = :token")
    Optional<Registration> findByQrTokenWithDetails(@Param("token") String token);

    // Find a pass in ONE event by its 8-character short code (typed by hand)
    @Query("""
           SELECT r FROM Registration r JOIN FETCH r.user JOIN FETCH r.event
           WHERE r.event.id = :eventId AND r.qrToken LIKE CONCAT(:prefix, '%')
           """)
    List<Registration> findByEventAndShortCode(@Param("eventId") Long eventId, @Param("prefix") String prefix);

    long countByEventId(Long eventId);
}