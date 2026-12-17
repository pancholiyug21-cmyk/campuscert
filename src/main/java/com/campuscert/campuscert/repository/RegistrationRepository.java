package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;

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
    // Registrations that CHECKED IN but don't have a certificate yet
    @Query("""
           SELECT r FROM Registration r
           JOIN FETCH r.user JOIN FETCH r.event e JOIN FETCH e.club
           WHERE e.id = :eventId
             AND EXISTS     (SELECT a FROM Attendance a  WHERE a.registration = r)
             AND NOT EXISTS (SELECT c FROM Certificate c WHERE c.registration = r)
           """)
    List<Registration> findAttendedWithoutCertificate(@Param("eventId") Long eventId);
    // Just the registration times since a date (for the chart)
    @Query("SELECT r.registeredAt FROM Registration r WHERE r.registeredAt >= :since")
    List<LocalDateTime> findRegistrationTimesSince(@Param("since") LocalDateTime since);

    // Latest registrations for "Recent activity"
    @Query("SELECT r FROM Registration r JOIN FETCH r.user JOIN FETCH r.event ORDER BY r.registeredAt DESC")
    List<Registration> findRecent(Pageable pageable);
}