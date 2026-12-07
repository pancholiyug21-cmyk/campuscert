package com.campuscert.campuscert.model;

import java.time.LocalDateTime;

public class Event {

    private Long id;
    private String title;
    private String clubName;
    private String category;
    private String venue;
    private LocalDateTime startAt;
    private int seatLimit;
    private int seatsTaken;

    public Event(Long id, String title, String clubName, String category,
                 String venue, LocalDateTime startAt, int seatLimit, int seatsTaken) {
        this.id = id;
        this.title = title;
        this.clubName = clubName;
        this.category = category;
        this.venue = venue;
        this.startAt = startAt;
        this.seatLimit = seatLimit;
        this.seatsTaken = seatsTaken;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getClubName() { return clubName; }
    public String getCategory() { return category; }
    public String getVenue() { return venue; }
    public LocalDateTime getStartAt() { return startAt; }
    public int getSeatLimit() { return seatLimit; }
    public int getSeatsTaken() { return seatsTaken; }

    public int getSeatsLeft() { return seatLimit - seatsTaken; }
    public boolean isFull() { return getSeatsLeft() <= 0; }
}