package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.model.Event;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class EventController {

    @GetMapping("/events")
    public String listEvents(Model model) {
        List<Event> events = List.of(
                new Event(1L, "Web Development Bootcamp", "Coding Club", "Workshop",
                        "Lab 3, IT Building", LocalDateTime.of(2026, 12, 15, 10, 0), 60, 42),
                new Event(2L, "AI & Machine Learning Talk", "Tech Society", "Seminar",
                        "Main Auditorium", LocalDateTime.of(2026, 12, 18, 14, 30), 200, 200),
                new Event(3L, "Inter-College Hackathon", "Coding Club", "Competition",
                        "Innovation Hub", LocalDateTime.of(2026, 12, 20, 9, 0), 120, 75),
                new Event(4L, "Photography Walk", "Arts Club", "Activity",
                        "Campus Main Gate", LocalDateTime.of(2026, 12, 22, 7, 0), 30, 12)
        );

        model.addAttribute("events", events);
        return "events";
    }
}