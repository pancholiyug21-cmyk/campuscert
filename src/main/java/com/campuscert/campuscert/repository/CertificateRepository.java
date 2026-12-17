package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    boolean existsByCode(String code);

    Optional<Certificate> findByCode(String code);

    Optional<Certificate> findByRegistrationId(Long registrationId);

    boolean existsByRegistrationEventId(Long eventId);

    long countByRegistrationEventId(Long eventId);

    // One certificate + everything needed to check who may download it
    @Query("""
           SELECT c FROM Certificate c
           JOIN FETCH c.registration r
           JOIN FETCH r.user
           JOIN FETCH r.event e
           JOIN FETCH e.club cl
           JOIN FETCH cl.coordinator
           WHERE c.id = :id
           """)
    Optional<Certificate> findByIdWithDetails(@Param("id") Long id);

    // "My certificates": newest first
    @Query("""
           SELECT c FROM Certificate c
           JOIN FETCH c.registration r
           JOIN FETCH r.event
           WHERE r.user.email = :email
           ORDER BY c.issuedAt DESC
           """)
    List<Certificate> findAllForUser(@Param("email") String email);

    // Certificate + its owner (to know if the person verifying IS the owner)
    @Query("SELECT c FROM Certificate c JOIN FETCH c.registration r JOIN FETCH r.user WHERE c.code = :code")
    Optional<Certificate> findByCodeWithOwner(@Param("code") String code);
}