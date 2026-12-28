package com.campuscert.campuscert.service;

import com.campuscert.campuscert.dto.ClubForm;
import com.campuscert.campuscert.model.AppUser;
import com.campuscert.campuscert.model.Club;
import com.campuscert.campuscert.repository.ClubRepository;
import com.campuscert.campuscert.repository.EventRepository;
import com.campuscert.campuscert.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClubService {

    private final ClubRepository clubRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public ClubService(ClubRepository clubRepository,
                       UserRepository userRepository,
                       EventRepository eventRepository) {
        this.clubRepository = clubRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    // ---------- Public ----------

    @Transactional(readOnly = true)
    public List<Club> approvedClubs() {
        return clubRepository.findByStatusWithCoordinator(Club.APPROVED);
    }

    public boolean isNameTaken(String name) {
        return clubRepository.existsByNameIgnoreCase(name.trim());
    }

    // ---------- Logged-in users ----------

    @Transactional(readOnly = true)
    @PreAuthorize("isAuthenticated()")
    public List<Club> myClubs(String email) {
        return clubRepository.findByCoordinatorEmailOrderByCreatedAtDesc(email);
    }

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public Club requestClub(ClubForm form, String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found."));

        String description = (form.getDescription() == null || form.getDescription().isBlank())
                ? null
                : form.getDescription().trim();

        Club club = new Club(form.getName().trim(), description, user);
        return clubRepository.save(club);
    }

    // ---------- Admin only ----------

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<Club> allClubsForReview() {
        return clubRepository.findAllForReview();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Club approve(Long clubId) {
        Club club = findClub(clubId);
        club.approve();          // dirty checking saves it
        return club;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Club reject(Long clubId) {
        Club club = findClub(clubId);
        club.reject();
        return club;
    }

    // Deletes a club, but only if no event belongs to it any more
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(Long clubId) {
        Club club = findClub(clubId);
        if (eventRepository.existsByClub_Id(clubId)) {
            throw new IllegalStateException(
                    "\"" + club.getName() + "\" still has events. Delete its events first.");
        }
        clubRepository.delete(club);
        return club.getName();
    }

    private Club findClub(Long clubId) {
        return clubRepository.findById(clubId)
                .orElseThrow(() -> new IllegalArgumentException("Club not found."));
    }
}