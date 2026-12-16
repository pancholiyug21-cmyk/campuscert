package com.campuscert.campuscert.service;

import com.campuscert.campuscert.model.AppUser;
import com.campuscert.campuscert.model.Event;
import com.campuscert.campuscert.model.Registration;
import com.campuscert.campuscert.repository.EventRepository;
import com.campuscert.campuscert.repository.RegistrationRepository;
import com.campuscert.campuscert.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campuscert.campuscert.repository.AttendanceRepository;

import java.security.SecureRandom;
import java.util.HexFormat;

@Service
public class RegistrationService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;

    public RegistrationService(RegistrationRepository registrationRepository,
                               EventRepository eventRepository,
                               UserRepository userRepository,
                               AttendanceRepository attendanceRepository) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.attendanceRepository = attendanceRepository;
    }

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public Registration register(Long eventId, String email) {
        // 1. Lock the event row: other registrations for this event must wait
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found."));

        // 2. Check the rules
        if (!event.isPublished()) {
            throw new IllegalStateException("This event isn't open for registration.");
        }
        if (event.hasStarted()) {
            throw new IllegalStateException("This event has already started.");
        }
        if (registrationRepository.existsByEventIdAndUserEmail(eventId, email)) {
            throw new IllegalStateException("You're already registered for this event.");
        }

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found."));

        // 3. Take a seat (throws "full" if none left) and save the registration
        event.takeSeat();
        return registrationRepository.save(new Registration(event, user, newToken()));
    }   // ← transaction ends here: changes saved, lock released

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public void cancel(Long eventId, String email) {
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found."));

        Registration registration = registrationRepository.findByEventIdAndUserEmail(eventId, email)
                .orElseThrow(() -> new IllegalStateException("You're not registered for this event."));

        if (event.hasStarted()) {
            throw new IllegalStateException("You can't cancel after the event has started.");
        }
        if (attendanceRepository.existsByRegistrationId(registration.getId())) {
            throw new IllegalStateException("You've already checked in, so this registration can't be cancelled.");
        }

        registrationRepository.delete(registration);
        event.releaseSeat();
    }

    // 32 random bytes → 64 hex characters. Impossible to guess.
    private String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}