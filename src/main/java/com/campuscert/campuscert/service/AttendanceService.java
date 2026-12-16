package com.campuscert.campuscert.service;

import com.campuscert.campuscert.dto.ScanResult;
import com.campuscert.campuscert.model.AppUser;
import com.campuscert.campuscert.model.Attendance;
import com.campuscert.campuscert.model.Event;
import com.campuscert.campuscert.model.Registration;
import com.campuscert.campuscert.repository.AttendanceRepository;
import com.campuscert.campuscert.repository.EventRepository;
import com.campuscert.campuscert.repository.RegistrationRepository;
import com.campuscert.campuscert.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("hh:mm a");

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final EventAccessService access;

    public AttendanceService(EventRepository eventRepository,
                             RegistrationRepository registrationRepository,
                             AttendanceRepository attendanceRepository,
                             UserRepository userRepository,
                             EventAccessService access) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.access = access;
    }

    @Transactional
    public ScanResult checkIn(Long eventId, String rawCode, Authentication auth) {
        // Lock the event row: scans for this event are handled one at a time
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found."));

        // Only the admin or THIS event's club coordinator may check people in
        access.requireCanManage(auth, event);

        String code = (rawCode == null) ? "" : rawCode.trim().toLowerCase();
        Registration registration;

        if (code.length() == 8) {
            // Short code typed by hand (only searches this event)
            List<Registration> matches = registrationRepository.findByEventAndShortCode(eventId, code);
            if (matches.size() != 1) {
                return result(event, "error", "No pass with code " + code.toUpperCase() + " for this event.", null);
            }
            registration = matches.get(0);
        } else {
            // Full token from the QR code
            Optional<Registration> found = registrationRepository.findByQrTokenWithDetails(code);
            if (found.isEmpty()) {
                return result(event, "error", "Invalid pass. This QR code isn't a CampusCert pass.", null);
            }
            registration = found.get();
            if (!registration.getEvent().getId().equals(eventId)) {
                return result(event, "error",
                        "Wrong event. This pass is for \"" + registration.getEvent().getTitle() + "\".",
                        registration.getUser().getFullName());
            }
        }

        String name = registration.getUser().getFullName();

        Optional<Attendance> existing = attendanceRepository.findByRegistrationId(registration.getId());
        if (existing.isPresent()) {
            return result(event, "already",
                    "Already checked in at " + existing.get().getScannedAt().format(TIME) + ".", name);
        }

        AppUser scanner = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new IllegalStateException("User not found."));
        attendanceRepository.save(new Attendance(registration, scanner));

        return result(event, "ok", "Checked in!", name);
    }

    private ScanResult result(Event event, String status, String message, String name) {
        long checkedIn = attendanceRepository.countByRegistrationEventId(event.getId());
        long registered = registrationRepository.countByEventId(event.getId());
        return new ScanResult(status, message, name, checkedIn, registered);
    }
}