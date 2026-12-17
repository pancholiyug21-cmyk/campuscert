package com.campuscert.campuscert.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "certificate")
public class Certificate {
    public void revoke(String reason) {
        if (revoked) {
            throw new IllegalStateException("This certificate is already revoked.");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Please give a reason for revoking.");
        }
        if (reason.trim().length() > 255) {
            throw new IllegalArgumentException("The reason must be at most 255 characters.");
        }
        this.revoked = true;
        this.revokedReason = reason.trim();
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_id")
    private Registration registration;

    // ----- Snapshots (copied when issued) -----
    private String recipientName;
    private String eventTitle;
    private String clubName;
    private LocalDate eventDate;

    private LocalDateTime issuedAt;
    private boolean revoked;
    private String revokedReason;

    protected Certificate() {}

    public Certificate(Registration registration, String code) {
        Event event = registration.getEvent();
        this.registration = registration;
        this.code = code;
        this.recipientName = registration.getUser().getFullName();
        this.eventTitle = event.getTitle();
        this.clubName = event.getClubName();
        this.eventDate = event.getStartAt().toLocalDate();
        this.issuedAt = LocalDateTime.now();
        this.revoked = false;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public Registration getRegistration() { return registration; }
    public String getRecipientName() { return recipientName; }
    public String getEventTitle() { return eventTitle; }
    public String getClubName() { return clubName; }
    public LocalDate getEventDate() { return eventDate; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public boolean isRevoked() { return revoked; }
    public String getRevokedReason() { return revokedReason; }
}