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
}