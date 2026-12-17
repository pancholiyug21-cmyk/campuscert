package com.campuscert.campuscert.service;

import com.campuscert.campuscert.model.Certificate;
import com.campuscert.campuscert.model.Event;
import com.campuscert.campuscert.model.Registration;
import com.campuscert.campuscert.repository.CertificateRepository;
import com.campuscert.campuscert.repository.EventRepository;
import com.campuscert.campuscert.repository.RegistrationRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.Optional;

@Service
public class CertificateService {

    // No 0/O or 1/I: they look alike when typed by hand
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CertificateRepository certificateRepository;
    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final EventAccessService access;

    public CertificateService(CertificateRepository certificateRepository,
                              RegistrationRepository registrationRepository,
                              EventRepository eventRepository,
                              EventAccessService access) {
        this.certificateRepository = certificateRepository;
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.access = access;
    }

    // Issues certificates to everyone who checked in and doesn't have one yet.
    // Returns how many were issued.
    @Transactional
    public int issueForEvent(Long eventId, Authentication auth) {
        // Lock the event so two clicks at once can't issue duplicates
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found."));
        access.requireCanManage(auth, event);

        List<Registration> attendees = registrationRepository.findAttendedWithoutCertificate(eventId);
        for (Registration registration : attendees) {
            certificateRepository.save(new Certificate(registration, newCode()));
        }
        return attendees.size();
    }

    // People type codes in many ways: " cert-7kq2xm ", "7KQ2XM"…
    // This turns all of them into the standard form "CERT-7KQ2XM".
    public static String normalizeCode(String raw) {
        if (raw == null) {
            return "";
        }
        String code = raw.trim().toUpperCase().replaceAll("\\s+", "");
        if (!code.startsWith("CERT-") && code.length() == 6) {
            code = "CERT-" + code;
        }
        return code;
    }

    @Transactional(readOnly = true)
    public Optional<Certificate> findByCode(String rawCode) {
        return certificateRepository.findByCode(normalizeCode(rawCode));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Certificate revoke(String rawCode, String reason) {
        Certificate certificate = certificateRepository.findByCode(normalizeCode(rawCode))
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found."));
        certificate.revoke(reason);    // dirty checking saves it
        return certificate;
    }

    // e.g. CERT-7KQ2XM (32^6 ≈ 1 billion possibilities)
    private String newCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder("CERT-");
            for (int i = 0; i < 6; i++) {
                sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
            }
            code = sb.toString();
        } while (certificateRepository.existsByCode(code));   // extremely rare, but never reuse a code
        return code;
    }
}