package com.campuscert.campuscert.service;

import com.campuscert.campuscert.model.Club;
import com.campuscert.campuscert.model.Event;
import com.campuscert.campuscert.model.Registration;
import com.campuscert.campuscert.model.VerificationLog;
import com.campuscert.campuscert.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")     // applies to EVERY method in this class
public class DashboardService {

    // Small records to carry results to the page
    public record Totals(long users, long activeClubs, long publishedEvents, long registrations,
                         long checkIns, long certificates, long verifications) {}

    public record VerificationBreakdown(long genuine, long revoked, long notFound) {}

    public record ChartData(List<String> labels, List<Long> values) {}

    private static final DateTimeFormatter CHART_DAY = DateTimeFormatter.ofPattern("dd MMM");

    private final UserRepository userRepository;
    private final ClubRepository clubRepository;
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final AttendanceRepository attendanceRepository;
    private final CertificateRepository certificateRepository;
    private final VerificationLogRepository verificationLogRepository;

    public DashboardService(UserRepository userRepository,
                            ClubRepository clubRepository,
                            EventRepository eventRepository,
                            RegistrationRepository registrationRepository,
                            AttendanceRepository attendanceRepository,
                            CertificateRepository certificateRepository,
                            VerificationLogRepository verificationLogRepository) {
        this.userRepository = userRepository;
        this.clubRepository = clubRepository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.attendanceRepository = attendanceRepository;
        this.certificateRepository = certificateRepository;
        this.verificationLogRepository = verificationLogRepository;
    }

    public Totals totals() {
        return new Totals(
                userRepository.count(),
                clubRepository.countByStatus(Club.APPROVED),
                eventRepository.countByStatus(Event.PUBLISHED),
                registrationRepository.count(),
                attendanceRepository.count(),
                certificateRepository.count(),
                verificationLogRepository.count()
        );
    }

    public VerificationBreakdown verificationBreakdown() {
        return new VerificationBreakdown(
                verificationLogRepository.countByResult(VerificationLog.GENUINE),
                verificationLogRepository.countByResult(VerificationLog.REVOKED),
                verificationLogRepository.countByResult(VerificationLog.NOT_FOUND)
        );
    }

    public List<EventRepository.EventStats> eventStats() {
        return eventRepository.findEventStats();
    }

    // Top 5 clubs by attendees (then by number of events)
    public List<ClubRepository.ClubStats> topClubs() {
        return clubRepository.findClubStats().stream()
                .sorted(Comparator.comparing(ClubRepository.ClubStats::getAttendees).reversed()
                        .thenComparing(ClubRepository.ClubStats::getEvents, Comparator.reverseOrder()))
                .limit(5)
                .toList();
    }

    // Registrations per day for the last 14 days (days with none = 0)
    public ChartData registrationsLast14Days() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.minusDays(13);

        List<LocalDateTime> times = registrationRepository.findRegistrationTimesSince(firstDay.atStartOfDay());

        // Group the times by day: {2026-12-16 → 3, 2026-12-17 → 1}
        Map<LocalDate, Long> perDay = times.stream()
                .collect(Collectors.groupingBy(LocalDateTime::toLocalDate, Collectors.counting()));

        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (LocalDate day = firstDay; !day.isAfter(today); day = day.plusDays(1)) {
            labels.add(day.format(CHART_DAY));
            values.add(perDay.getOrDefault(day, 0L));
        }
        return new ChartData(labels, values);
    }

    public List<Registration> recentRegistrations() {
        return registrationRepository.findRecent(PageRequest.of(0, 5));
    }

    public List<VerificationLog> recentVerifications() {
        return verificationLogRepository.findTop5ByOrderByVerifiedAtDesc();
    }
}