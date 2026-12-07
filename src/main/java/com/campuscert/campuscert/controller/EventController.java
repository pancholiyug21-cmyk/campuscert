package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.repository.EventRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EventController {

    private final EventRepository eventRepository;

    // Spring automatically passes in the repository ("dependency injection")
    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping("/events")
    public String listEvents(Model model) {
        model.addAttribute("events", eventRepository.findAllByOrderByStartAtAsc());
        return "events";
    }
}