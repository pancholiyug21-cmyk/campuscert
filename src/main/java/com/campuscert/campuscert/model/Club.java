package com.campuscert.campuscert.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "club")
public class Club {

    public static final String PENDING = "pending";
    public static final String APPROVED = "approved";
    public static final String REJECTED = "rejected";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private String status;

    // Many clubs → one user (the coordinator)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coordinator_id")
    private AppUser coordinator;

    @Column(insertable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime reviewedAt;

    protected Club() {}

    public Club(String name, String description, AppUser coordinator) {
        this.name = name;
        this.description = description;
        this.coordinator = coordinator;
        this.status = PENDING;
    }

    public void approve() {
        requirePending();
        this.status = APPROVED;
        this.reviewedAt = LocalDateTime.now();
    }

    public void reject() {
        requirePending();
        this.status = REJECTED;
        this.reviewedAt = LocalDateTime.now();
    }

    // A club can only be reviewed once
    private void requirePending() {
        if (!PENDING.equals(status)) {
            throw new IllegalStateException("This club request has already been reviewed.");
        }
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public AppUser getCoordinator() { return coordinator; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }

    public boolean isPending()  { return PENDING.equals(status); }
    public boolean isApproved() { return APPROVED.equals(status); }
    public boolean isRejected() { return REJECTED.equals(status); }
}