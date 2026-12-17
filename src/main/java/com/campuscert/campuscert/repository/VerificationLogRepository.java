package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.VerificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VerificationLogRepository extends JpaRepository<VerificationLog, Long> {

    // A "projection": the query returns just these two values per row
    interface CertificateVerificationCount {
        Long getCertificateId();
        Long getTotal();
    }

    // How many times was each of these certificates verified? (ONE query for all of them)
    @Query("""
           SELECT v.certificate.id AS certificateId, COUNT(v) AS total
           FROM VerificationLog v
           WHERE v.certificate.id IN :ids
           GROUP BY v.certificate.id
           """)
    List<CertificateVerificationCount> countByCertificateIds(@Param("ids") List<Long> ids);
    long countByResult(String result);

    // Spring reads "Top5" as "LIMIT 5"
    List<VerificationLog> findTop5ByOrderByVerifiedAtDesc();
}