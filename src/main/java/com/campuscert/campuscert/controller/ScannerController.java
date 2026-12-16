package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.dto.ScanRequest;
import com.campuscert.campuscert.dto.ScanResult;
import com.campuscert.campuscert.model.Event;
import com.campuscert.campuscert.repository.AttendanceRepository;
import com.campuscert.campuscert.repository.EventRepository;
import com.campuscert.campuscert.repository.RegistrationRepository;
import com.campuscert.campuscert.service.AttendanceService;
import com.campuscert.campuscert.service.EventAccessService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/events/{id}/scan")
public class ScannerController {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceService attendanceService;
    private final EventAccessService access;

    public ScannerController(EventRepository eventRepository,
                             RegistrationRepository registrationRepository,
                             AttendanceRepository attendanceRepository,
                             AttendanceService attendanceService,
                             EventAccessService access) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.attendanceRepository = attendanceRepository;
        this.attendanceService = attendanceService;
        this.access = access;
    }

    // GET /events/5/scan → the scanner page (HTML)
    @GetMapping
    public String scannerPage(@PathVariable Long id, Model model, Authentication auth) {
        Event event = eventRepository.findByIdWithClub(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        access.requireCanManage(auth, event);

        model.addAttribute("event", event);
        model.addAttribute("checkedIn", attendanceRepository.countByRegistrationEventId(id));
        model.addAttribute("registered", registrationRepository.countByEventId(id));
        model.addAttribute("recent", attendanceRepository.findRecentForEvent(id, PageRequest.of(0, 10)));
        return "scanner";
    }

    // POST /events/5/scan → the API (JSON in, JSON out)
    @PostMapping
    @ResponseBody
    public ScanResult scan(@PathVariable Long id, @RequestBody ScanRequest request, Authentication auth) {
        try {
            return attendanceService.checkIn(id, request.token(), auth);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return new ScanResult("error", e.getMessage(), null, 0, 0);
        }
    }
}