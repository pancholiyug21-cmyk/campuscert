package com.campuscert.campuscert.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "event")
public class Event {

    public static final String DRAFT = "draft";
    public static final String PUBLISHED = "published";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    // Many events → one club
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "club_id")
    private Club club;

    private String category;
    private String venue;
    private LocalDateTime startAt;
    private int seatLimit;
    private int seatsTaken;
    private String status;

    protected Event() {}

    public Event(String title, Club club, String category,
                 String venue, LocalDateTime startAt, int seatLimit) {
        this.title = title;
        this.club = club;
        this.category = category;
        this.venue = venue;
        this.startAt = startAt;
        this.seatLimit = seatLimit;
        this.seatsTaken = 0;
        this.status = DRAFT;
    }

    public void updateDetails(String title, Club club, String category,
                              String venue, LocalDateTime startAt, int seatLimit) {
        this.title = title;
        this.club = club;
        this.category = category;
        this.venue = venue;
        this.startAt = startAt;
        this.seatLimit = seatLimit;
    }

    public void publish()   { this.status = PUBLISHED; }
    public void unpublish() { this.status = DRAFT; }

    public boolean hasStarted() {
        return startAt.isBefore(LocalDateTime.now());
    }

    public void takeSeat() {
        if (isFull()) {
            throw new IllegalStateException("Sorry, this event is full.");
        }
        this.seatsTaken++;
    }

    public void releaseSeat() {
        if (seatsTaken > 0) {
            this.seatsTaken--;
        }
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Club getClub() { return club; }
    public String getCategory() { return category; }
    public String getVenue() { return venue; }
    public LocalDateTime getStartAt() { return startAt; }
    public int getSeatLimit() { return seatLimit; }
    public int getSeatsTaken() { return seatsTaken; }
    public String getStatus() { return status; }

    // Keeps old templates working: ${event.clubName} still works
    public String getClubName() { return club.getName(); }

    public boolean isPublished() { return PUBLISHED.equals(status); }
    public int getSeatsLeft() { return seatLimit - seatsTaken; }
    public boolean isFull() { return getSeatsLeft() <= 0; }
}