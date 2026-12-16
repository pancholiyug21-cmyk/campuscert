package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.Event;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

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
}