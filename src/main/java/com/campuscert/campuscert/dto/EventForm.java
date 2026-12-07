package com.campuscert.campuscert.dto;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public class EventForm {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must be at most 200 characters")
    private String title;

    @NotBlank(message = "Club name is required")
    @Size(max = 120, message = "Club name must be at most 120 characters")
    private String clubName;

    @NotBlank(message = "Please choose a category")
    private String category;

    @NotBlank(message = "Venue is required")
    @Size(max = 200, message = "Venue must be at most 200 characters")
    private String venue;

    @NotNull(message = "Date and time are required")
    @Future(message = "The event must be in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startAt;

    @NotNull(message = "Seat limit is required")
    @Min(value = 1, message = "There must be at least 1 seat")
    @Max(value = 5000, message = "At most 5000 seats")
    private Integer seatLimit;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public LocalDateTime getStartAt() { return startAt; }
    public void setStartAt(LocalDateTime startAt) { this.startAt = startAt; }

    public Integer getSeatLimit() { return seatLimit; }
    public void setSeatLimit(Integer seatLimit) { this.seatLimit = seatLimit; }

    // Fill a form with an existing event's values (for the edit page)
    public static EventForm fromEvent(com.campuscert.campuscert.model.Event event) {
        EventForm form = new EventForm();
        form.setTitle(event.getTitle());
        form.setClubName(event.getClubName());
        form.setCategory(event.getCategory());
        form.setVenue(event.getVenue());
        form.setStartAt(event.getStartAt());
        form.setSeatLimit(event.getSeatLimit());
        return form;
    }
}
