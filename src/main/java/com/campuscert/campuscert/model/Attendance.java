package com.campuscert.campuscert.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "attendance")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One registration → at most one attendance
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_id")
    private Registration registration;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scanned_by")
    private AppUser scannedBy;

    private LocalDateTime scannedAt;

    protected Attendance() {}

    public Attendance(Registration registration, AppUser scannedBy) {
        this.registration = registration;
        this.scannedBy = scannedBy;
        this.scannedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Registration getRegistration() { return registration; }
    public AppUser getScannedBy() { return scannedBy; }
    public LocalDateTime getScannedAt() { return scannedAt; }
}