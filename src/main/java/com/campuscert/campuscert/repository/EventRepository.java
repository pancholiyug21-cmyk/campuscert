package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    // Public list (JOIN FETCH avoids the N+1 problem)
    @Query("SELECT e FROM Event e JOIN FETCH e.club WHERE e.status = :status ORDER BY e.startAt")
    List<Event> findByStatusWithClub(@Param("status") String status);

    // Admin: every event
    @Query("SELECT e FROM Event e JOIN FETCH e.club ORDER BY e.startAt")
    List<Event> findAllWithClub();

    // Coordinator: only events of clubs they coordinate
    @Query("SELECT e FROM Event e JOIN FETCH e.club c WHERE c.coordinator.email = :email ORDER BY e.startAt")
    List<Event> findAllForCoordinator(@Param("email") String email);

    // One event + its club + the club's coordinator (needed for the permission check)
    @Query("SELECT e FROM Event e JOIN FETCH e.club c JOIN FETCH c.coordinator WHERE e.id = :id")
    Optional<Event> findByIdWithClub(@Param("id") Long id);
}