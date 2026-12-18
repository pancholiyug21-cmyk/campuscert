package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.dto.EventForm;
import com.campuscert.campuscert.model.Club;
import com.campuscert.campuscert.model.Event;
import com.campuscert.campuscert.repository.EventRepository;
import com.campuscert.campuscert.service.EventAccessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import com.campuscert.campuscert.repository.RegistrationRepository;
import com.campuscert.campuscert.repository.AttendanceRepository;
import com.campuscert.campuscert.repository.CertificateRepository;
import org.springframework.data.domain.Sort;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/events")
public class EventController {

    private static final List<String> CATEGORIES =
            List.of("Workshop", "Seminar", "Competition", "Activity", "Cultural", "Sports");

    private final EventRepository eventRepository;
    private final EventAccessService access;
    private final RegistrationRepository registrationRepository;
    private final AttendanceRepository attendanceRepository;
    private final CertificateRepository certificateRepository;

    public EventController(EventRepository eventRepository, EventAccessService access,
                           RegistrationRepository registrationRepository,
                           AttendanceRepository attendanceRepository,
                           CertificateRepository certificateRepository) {
        this.eventRepository = eventRepository;
        this.access = access;
        this.registrationRepository = registrationRepository;
        this.attendanceRepository = attendanceRepository;
        this.certificateRepository = certificateRepository;
    }

    // ---------- Public ----------

    // GET /events?view=upcoming|past&q=...&category=...
    @GetMapping
    public String listEvents(@RequestParam(defaultValue = "upcoming") String view,
                             @RequestParam(required = false) String q,
                             @RequestParam(required = false) String category,
                             Model model) {
        boolean past = "past".equals(view);
        LocalDateTime now = LocalDateTime.now();

        // Upcoming = from now on; Past = everything before now
        LocalDateTime from = past ? LocalDateTime.of(2000, 1, 1, 0, 0) : now;
        LocalDateTime to   = past ? now : LocalDateTime.of(9999, 12, 31, 23, 59);

        String cleanQ = (q == null) ? "" : q.trim();
        String pattern = cleanQ.isEmpty() ? "" : "%" + cleanQ.toLowerCase() + "%";
        // Only accept known categories (ignore anything else typed into the URL)
        String cleanCategory = (category != null && CATEGORIES.contains(category)) ? category : "";

        Sort sort = past ? Sort.by("startAt").descending() : Sort.by("startAt").ascending();

        model.addAttribute("events", eventRepository.searchPublished(from, to, cleanCategory, pattern, sort));
        model.addAttribute("view", past ? "past" : "upcoming");
        model.addAttribute("q", cleanQ);
        model.addAttribute("category", cleanCategory);
        model.addAttribute("categories", CATEGORIES);
        return "events";
    }

    @GetMapping("/{id}")
    public String showEvent(@PathVariable Long id, Model model, Authentication auth) {
        Event event = findEventOr404(id);
        boolean canEdit = access.canManage(auth, event);
        if (!event.isPublished() && !canEdit) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }
        model.addAttribute("event", event);
        model.addAttribute("canEdit", canEdit);

        // Student: am I registered? do I have a certificate?
        if (access.isLoggedIn(auth)) {
            registrationRepository.findByEventIdAndUserEmail(id, auth.getName()).ifPresent(r -> {
                model.addAttribute("myRegistration", r);
                certificateRepository.findByRegistrationId(r.getId())
                        .ifPresent(c -> model.addAttribute("myCertificate", c));
            });
        }

        // Coordinator/admin: numbers for the certificates box
        if (canEdit) {
            model.addAttribute("checkedInCount", attendanceRepository.countByRegistrationEventId(id));
            model.addAttribute("certificateCount", certificateRepository.countByRegistrationEventId(id));
        }
        return "event-detail";
    }

    // ---------- Management (admins + coordinators) ----------

    @GetMapping("/manage")
    public String manageEvents(Model model, Authentication auth) {
        if (!access.canManageAnyEvents(auth)) {
            throw new AccessDeniedException("You need an approved club to manage events.");
        }
        List<Event> events = access.isAdmin(auth)
                ? eventRepository.findAllWithClub()
                : eventRepository.findAllForCoordinator(auth.getName());
        model.addAttribute("events", events);
        return "events-manage";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model, Authentication auth) {
        List<Club> clubs = requireManageableClubs(auth);
        model.addAttribute("eventForm", new EventForm());
        addFormOptions(model, clubs, null);
        return "event-form";
    }

    @PostMapping
    public String createEvent(@Valid @ModelAttribute("eventForm") EventForm form,
                              BindingResult result,
                              Model model,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {
        List<Club> clubs = requireManageableClubs(auth);
        Club club = findAllowedClub(clubs, form.getClubId());
        if (form.getClubId() != null && club == null) {
            result.rejectValue("clubId", "notAllowed", "You can't create events for this club");
        }
        if (result.hasErrors()) {
            addFormOptions(model, clubs, null);
            return "event-form";
        }

        Event event = new Event(form.getTitle().trim(), club, form.getCategory(),
                form.getVenue().trim(), form.getStartAt(), form.getSeatLimit());
        Event saved = eventRepository.save(event);

        redirectAttributes.addFlashAttribute("successMessage",
                "Event created as a draft. Publish it when you're ready for students to see it.");
        return "redirect:/events/" + saved.getId();
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Authentication auth) {
        Event event = findEventOr404(id);
        access.requireCanManage(auth, event);
        model.addAttribute("eventForm", EventForm.fromEvent(event));
        addFormOptions(model, access.manageableClubs(auth), id);
        return "event-form";
    }

    @PostMapping("/{id}/edit")
    public String updateEvent(@PathVariable Long id,
                              @Valid @ModelAttribute("eventForm") EventForm form,
                              BindingResult result,
                              Model model,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {
        Event event = findEventOr404(id);
        access.requireCanManage(auth, event);

        List<Club> clubs = access.manageableClubs(auth);
        Club club = findAllowedClub(clubs, form.getClubId());
        if (form.getClubId() != null && club == null) {
            result.rejectValue("clubId", "notAllowed", "You can't move events to this club");
        }
        if (form.getSeatLimit() != null && form.getSeatLimit() < event.getSeatsTaken()) {
            result.rejectValue("seatLimit", "seatLimit.tooSmall",
                    "Can't be lower than seats already taken (" + event.getSeatsTaken() + ")");
        }
        if (result.hasErrors()) {
            addFormOptions(model, clubs, id);
            return "event-form";
        }

        event.updateDetails(form.getTitle().trim(), club, form.getCategory(),
                form.getVenue().trim(), form.getStartAt(), form.getSeatLimit());
        eventRepository.save(event);

        redirectAttributes.addFlashAttribute("successMessage", "Changes saved.");
        return "redirect:/events/" + id;
    }

    @PostMapping("/{id}/publish")
    public String publishEvent(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        Event event = findEventOr404(id);
        access.requireCanManage(auth, event);
        event.publish();
        eventRepository.save(event);
        redirectAttributes.addFlashAttribute("successMessage", "\"" + event.getTitle() + "\" is now published.");
        return "redirect:/events/manage";
    }

    @PostMapping("/{id}/unpublish")
    public String unpublishEvent(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        Event event = findEventOr404(id);
        access.requireCanManage(auth, event);
        event.unpublish();
        eventRepository.save(event);
        redirectAttributes.addFlashAttribute("successMessage", "\"" + event.getTitle() + "\" moved back to draft.");
        return "redirect:/events/manage";
    }

    @PostMapping("/{id}/delete")
    public String deleteEvent(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        Event event = findEventOr404(id);
        access.requireCanManage(auth, event);

        if (certificateRepository.existsByRegistrationEventId(id)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "\"" + event.getTitle() + "\" has issued certificates, so it can't be deleted. Unpublish it instead.");
            return "redirect:/events/manage";
        }

        eventRepository.delete(event);
        redirectAttributes.addFlashAttribute("successMessage", "\"" + event.getTitle() + "\" was deleted.");
        return "redirect:/events/manage";
    }

    // ---------- Helpers ----------

    private Event findEventOr404(Long id) {
        return eventRepository.findByIdWithClub(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    private List<Club> requireManageableClubs(Authentication auth) {
        List<Club> clubs = access.manageableClubs(auth);
        if (clubs.isEmpty()) {
            throw new AccessDeniedException("You need an approved club to create events.");
        }
        return clubs;
    }

    // The chosen club must be one this user is allowed to use
    private Club findAllowedClub(List<Club> clubs, Long clubId) {
        if (clubId == null) return null;
        return clubs.stream().filter(c -> c.getId().equals(clubId)).findFirst().orElse(null);
    }

    private void addFormOptions(Model model, List<Club> clubs, Long eventId) {
        model.addAttribute("clubs", clubs);
        model.addAttribute("categories", CATEGORIES);
        if (eventId != null) {
            model.addAttribute("eventId", eventId);
        }
    }
}