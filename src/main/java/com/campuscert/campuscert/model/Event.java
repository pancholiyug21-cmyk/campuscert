package com.campuscert.campuscert.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "event")
public class Event {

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

    // JPA needs an empty constructor to create objects from database rows
    protected Event() {}
    // Used when creating a new event from the form
    public Event(String title, String clubName, String category,
                 String venue, LocalDateTime startAt, int seatLimit) {
        this.title = title;
        this.clubName = clubName;
        this.category = category;
        this.venue = venue;
        this.startAt = startAt;
        this.seatLimit = seatLimit;
        this.seatsTaken = 0;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getClubName() { return clubName; }
    public String getCategory() { return category; }
    public String getVenue() { return venue; }
    public LocalDateTime getStartAt() { return startAt; }
    public int getSeatLimit() { return seatLimit; }
    public int getSeatsTaken() { return seatsTaken; }

    // Calculated values: not stored in the database
    public int getSeatsLeft() { return seatLimit - seatsTaken; }
    public boolean isFull() { return getSeatsLeft() <= 0; }
}