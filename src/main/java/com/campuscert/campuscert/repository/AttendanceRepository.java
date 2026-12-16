package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.Attendance;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByRegistrationId(Long registrationId);

    boolean existsByRegistrationId(Long registrationId);

    // How many people checked in to this event?
    long countByRegistrationEventId(Long eventId);

    // Latest check-ins for the scanner page (the Pageable limits how many)
    @Query("""
           SELECT a FROM Attendance a
           JOIN FETCH a.registration r JOIN FETCH r.user
           WHERE r.event.id = :eventId
           ORDER BY a.scannedAt DESC
           """)
    List<Attendance> findRecentForEvent(@Param("eventId") Long eventId, Pageable pageable);
}