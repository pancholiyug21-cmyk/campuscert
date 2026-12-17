package com.campuscert.campuscert.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "verification_log")
public class VerificationLog {

    public static final String GENUINE = "genuine";
    public static final String REVOKED = "revoked";
    public static final String NOT_FOUND = "not_found";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Optional: null when the code didn't match any certificate
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "certificate_id")
    private Certificate certificate;

    private String codeTried;
    private String result;
    private LocalDateTime verifiedAt;

    protected VerificationLog() {}

    public VerificationLog(Certificate certificate, String codeTried, String result) {
        this.certificate = certificate;
        this.codeTried = codeTried;
        this.result = result;
        this.verifiedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Certificate getCertificate() { return certificate; }
    public String getCodeTried() { return codeTried; }
    public String getResult() { return result; }
    public LocalDateTime getVerifiedAt() { return verifiedAt; }
}