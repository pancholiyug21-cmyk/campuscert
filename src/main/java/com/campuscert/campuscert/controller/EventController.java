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

    // ---------- Public pages ----------

    // GET /events → only PUBLISHED events (what students see)
    @GetMapping
    public String listEvents(Model model) {
        model.addAttribute("events", eventRepository.findByStatusOrderByStartAtAsc(Event.PUBLISHED));
        return "events";
    }

    // GET /events/5 → one event's details
    @GetMapping("/{id}")
    public String showEvent(@PathVariable Long id, Model model,
                            jakarta.servlet.http.HttpServletRequest request) {
        Event event = findEventOr404(id);
        // Only admins can see drafts. Everyone else gets 404
        if (!event.isPublished() && !request.isUserInRole("ADMIN")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }
        model.addAttribute("event", event);
        return "event-detail";
    }

    // ---------- Management pages ----------

    // GET /events/manage → ALL events (drafts too) with action buttons
    @GetMapping("/manage")
    public String manageEvents(Model model) {
        model.addAttribute("events", eventRepository.findAllByOrderByStartAtAsc());
        return "events-manage";
    }

    // GET /events/new → empty form
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("eventForm", new EventForm());
        model.addAttribute("categories", CATEGORIES);
        return "event-form";
    }

    // POST /events → create (as draft)
    @PostMapping
    public String createEvent(@Valid @ModelAttribute("eventForm") EventForm form,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", CATEGORIES);
            return "event-form";
        }

        Event event = new Event(
                form.getTitle().trim(), form.getClubName().trim(), form.getCategory(),
                form.getVenue().trim(), form.getStartAt(), form.getSeatLimit());
        Event saved = eventRepository.save(event);

        redirectAttributes.addFlashAttribute("successMessage",
                "Event created as a draft. Publish it when you're ready for students to see it.");
        return "redirect:/events/" + saved.getId();
    }

    // GET /events/5/edit → form pre-filled with the event's current values
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Event event = findEventOr404(id);
        model.addAttribute("eventForm", EventForm.fromEvent(event));
        model.addAttribute("eventId", id);
        model.addAttribute("categories", CATEGORIES);
        return "event-form";
    }

    // POST /events/5/edit → save changes
    @PostMapping("/{id}/edit")
    public String updateEvent(@PathVariable Long id,
                              @Valid @ModelAttribute("eventForm") EventForm form,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        Event event = findEventOr404(id);

        // Extra rule: can't reduce seats below what's already taken
        if (form.getSeatLimit() != null && form.getSeatLimit() < event.getSeatsTaken()) {
            result.rejectValue("seatLimit", "seatLimit.tooSmall",
                    "Can't be lower than seats already taken (" + event.getSeatsTaken() + ")");
        }

        if (result.hasErrors()) {
            model.addAttribute("eventId", id);
            model.addAttribute("categories", CATEGORIES);
            return "event-form";
        }

        event.updateDetails(
                form.getTitle().trim(), form.getClubName().trim(), form.getCategory(),
                form.getVenue().trim(), form.getStartAt(), form.getSeatLimit());
        eventRepository.save(event);

        redirectAttributes.addFlashAttribute("successMessage", "Changes saved.");
        return "redirect:/events/" + id;
    }

    // POST /events/5/publish
    @PostMapping("/{id}/publish")
    public String publishEvent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Event event = findEventOr404(id);
        event.publish();
        eventRepository.save(event);
        redirectAttributes.addFlashAttribute("successMessage", "\"" + event.getTitle() + "\" is now published.");
        return "redirect:/events/manage";
    }

    // POST /events/5/unpublish
    @PostMapping("/{id}/unpublish")
    public String unpublishEvent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Event event = findEventOr404(id);
        event.unpublish();
        eventRepository.save(event);
        redirectAttributes.addFlashAttribute("successMessage", "\"" + event.getTitle() + "\" moved back to draft.");
        return "redirect:/events/manage";
    }

    // POST /events/5/delete
    @PostMapping("/{id}/delete")
    public String deleteEvent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Event event = findEventOr404(id);
        eventRepository.delete(event);
        redirectAttributes.addFlashAttribute("successMessage", "\"" + event.getTitle() + "\" was deleted.");
        return "redirect:/events/manage";
    }

    // ---------- Helper ----------

    private Event findEventOr404(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }
}