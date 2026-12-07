package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.dto.EventForm;
import com.campuscert.campuscert.model.Event;
import com.campuscert.campuscert.repository.EventRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/events")
public class EventController {

    private static final List<String> CATEGORIES =
            List.of("Workshop", "Seminar", "Competition", "Activity", "Cultural", "Sports");

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    // GET /events → list of all events
    @GetMapping
    public String listEvents(Model model) {
        model.addAttribute("events", eventRepository.findAllByOrderByStartAtAsc());
        return "events";
    }

    // GET /events/new → empty form
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("eventForm", new EventForm());
        model.addAttribute("categories", CATEGORIES);
        return "event-form";
    }

    // POST /events → validate and save
    @PostMapping
    public String createEvent(@Valid @ModelAttribute("eventForm") EventForm form,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("categories", CATEGORIES);
            return "event-form";   // show the form again, with error messages
        }

        Event event = new Event(
                form.getTitle().trim(),
                form.getClubName().trim(),
                form.getCategory(),
                form.getVenue().trim(),
                form.getStartAt(),
                form.getSeatLimit()
        );
        Event saved = eventRepository.save(event);

        redirectAttributes.addFlashAttribute("successMessage", "Event created successfully!");
        return "redirect:/events/" + saved.getId();
    }

    // GET /events/5 → details of one event
    @GetMapping("/{id}")
    public String showEvent(@PathVariable Long id, Model model) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        model.addAttribute("event", event);
        return "event-detail";
    }
}