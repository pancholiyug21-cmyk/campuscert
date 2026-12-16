package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.model.Registration;
import com.campuscert.campuscert.repository.RegistrationRepository;
import com.campuscert.campuscert.service.EventAccessService;
import com.campuscert.campuscert.service.QrCodeService;
import com.campuscert.campuscert.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.campuscert.campuscert.repository.AttendanceRepository;

@Controller
public class RegistrationController {

    private final RegistrationService registrationService;
    private final RegistrationRepository registrationRepository;
    private final QrCodeService qrCodeService;
    private final EventAccessService access;
    private final AttendanceRepository attendanceRepository;

    public RegistrationController(RegistrationService registrationService,
                                  RegistrationRepository registrationRepository,
                                  QrCodeService qrCodeService,
                                  EventAccessService access,
                                  AttendanceRepository attendanceRepository) {
        this.registrationService = registrationService;
        this.registrationRepository = registrationRepository;
        this.qrCodeService = qrCodeService;
        this.access = access;
        this.attendanceRepository = attendanceRepository;
    }

    // POST /events/5/register
    @PostMapping("/events/{id}/register")
    public String register(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            Registration registration = registrationService.register(id, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "You're registered! Show this QR pass at the entrance.");
            return "redirect:/registrations/" + registration.getId();
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/events/" + id;
        }
    }

    // POST /events/5/cancel
    @PostMapping("/events/{id}/cancel")
    public String cancel(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            registrationService.cancel(id, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration cancelled. Your seat has been released.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/events/" + id;
    }

    // GET /registrations → "My passes"
    @GetMapping("/registrations")
    public String myRegistrations(Model model, Authentication auth) {
        model.addAttribute("registrations", registrationRepository.findAllForUser(auth.getName()));
        return "my-registrations";
    }

    // GET /registrations/7 → the pass page
    @GetMapping("/registrations/{id}")
    public String showPass(@PathVariable Long id, Model model, Authentication auth) {
        var registration = findOwnRegistration(id, auth);
        model.addAttribute("registration", registration);
        attendanceRepository.findByRegistrationId(registration.getId())
                .ifPresent(a -> model.addAttribute("attendance", a));
        return "registration-pass";
    }

    // GET /registrations/7/qr.png → the QR image itself
    @GetMapping(value = "/registrations/{id}/qr.png", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public byte[] qrImage(@PathVariable Long id, Authentication auth) {
        Registration registration = findOwnRegistration(id, auth);
        return qrCodeService.toPng(registration.getQrToken(), 320);
    }

    // Only the owner (or an admin) can see a pass. Everyone else gets 404
    private Registration findOwnRegistration(Long id, Authentication auth) {
        Registration registration = registrationRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean isOwner = registration.getUser().getEmail().equals(auth.getName());
        if (!isOwner && !access.isAdmin(auth)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return registration;
    }
}