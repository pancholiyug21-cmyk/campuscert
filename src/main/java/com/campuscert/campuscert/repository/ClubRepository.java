package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClubRepository extends JpaRepository<Club, Long> {

    // Public page: approved clubs + their coordinators, loaded in ONE query
    @Query("SELECT c FROM Club c JOIN FETCH c.coordinator WHERE c.status = :status ORDER BY c.name")
    List<Club> findByStatusWithCoordinator(@Param("status") String status);

    // Admin page: all clubs, pending first, newest first
    @Query("""
           SELECT c FROM Club c JOIN FETCH c.coordinator
           ORDER BY CASE WHEN c.status = 'pending' THEN 0 ELSE 1 END, c.createdAt DESC
           """)
    List<Club> findAllForReview();

    // "My clubs": Spring follows the relationship: coordinator → email
    List<Club> findByCoordinatorEmailOrderByCreatedAtDesc(String email);

    boolean existsByNameIgnoreCase(String name);
    // Approved clubs (for the admin's dropdown)
    List<Club> findByStatusOrderByName(String status);

    // Approved clubs this user coordinates (for a coordinator's dropdown)
    List<Club> findByStatusAndCoordinatorEmailOrderByName(String status, String email);

    // Does this user coordinate at least one approved club?
    boolean existsByStatusAndCoordinatorEmail(String status, String email);
    long countByStatus(String status);

    interface ClubStats {
        String getName();
        Long getEvents();
        Long getAttendees();
    }

    @Query("""
           SELECT c.name AS name,
                  (SELECT COUNT(e) FROM Event e WHERE e.club = c) AS events,
                  (SELECT COUNT(a) FROM Attendance a WHERE a.registration.event.club = c) AS attendees
           FROM Club c
           WHERE c.status = 'approved'
           """)
    List<ClubStats> findClubStats();
}