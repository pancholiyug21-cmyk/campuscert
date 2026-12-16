package com.campuscert.campuscert.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "registration")
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    private String qrToken;

    @Column(insertable = false, updatable = false)
    private LocalDateTime registeredAt;

    protected Registration() {}

    public Registration(Event event, AppUser user, String qrToken) {
        this.event = event;
        this.user = user;
        this.qrToken = qrToken;
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public AppUser getUser() { return user; }
    public String getQrToken() { return qrToken; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }

    // Short, human-readable code shown under the QR (first 8 characters)
    public String getShortCode() {
        return qrToken.substring(0, 8).toUpperCase();
    }
}