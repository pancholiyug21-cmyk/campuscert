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
    private String clubName;
    private String category;
    private String venue;
    private LocalDateTime startAt;
    private int seatLimit;
    private int seatsTaken;
    private String status;

    protected Event() {}

    // New events always start as drafts
    public Event(String title, String clubName, String category,
                 String venue, LocalDateTime startAt, int seatLimit) {
        this.title = title;
        this.clubName = clubName;
        this.category = category;
        this.venue = venue;
        this.startAt = startAt;
        this.seatLimit = seatLimit;
        this.seatsTaken = 0;
        this.status = DRAFT;
    }

    // Used by the edit form
    public void updateDetails(String title, String clubName, String category,
                              String venue, LocalDateTime startAt, int seatLimit) {
        this.title = title;
        this.clubName = clubName;
        this.category = category;
        this.venue = venue;
        this.startAt = startAt;
        this.seatLimit = seatLimit;
    }

    public void publish()   { this.status = PUBLISHED; }
    public void unpublish() { this.status = DRAFT; }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getClubName() { return clubName; }
    public String getCategory() { return category; }
    public String getVenue() { return venue; }
    public LocalDateTime getStartAt() { return startAt; }
    public int getSeatLimit() { return seatLimit; }
    public int getSeatsTaken() { return seatsTaken; }
    public String getStatus() { return status; }

    public boolean isPublished() { return PUBLISHED.equals(status); }
    public int getSeatsLeft() { return seatLimit - seatsTaken; }
    public boolean isFull() { return getSeatsLeft() <= 0; }
}