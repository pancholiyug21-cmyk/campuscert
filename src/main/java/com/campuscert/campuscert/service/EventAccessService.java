package com.campuscert.campuscert.service;

import com.campuscert.campuscert.model.Club;
import com.campuscert.campuscert.model.Event;
import com.campuscert.campuscert.repository.ClubRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventAccessService {

    private final ClubRepository clubRepository;

    public EventAccessService(ClubRepository clubRepository) {
        this.clubRepository = clubRepository;
    }

    public boolean isLoggedIn(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }

    public boolean isAdmin(Authentication auth) {
        return isLoggedIn(auth) && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    // Can this user manage events at all? (Admin, or coordinator of an approved club)
    @Transactional(readOnly = true)
    public boolean canManageAnyEvents(Authentication auth) {
        if (!isLoggedIn(auth)) return false;
        return isAdmin(auth) || clubRepository.existsByStatusAndCoordinatorEmail(Club.APPROVED, auth.getName());
    }

    // Which clubs may this user create events for?
    @Transactional(readOnly = true)
    public List<Club> manageableClubs(Authentication auth) {
        if (!isLoggedIn(auth)) return List.of();
        if (isAdmin(auth)) return clubRepository.findByStatusOrderByName(Club.APPROVED);
        return clubRepository.findByStatusAndCoordinatorEmailOrderByName(Club.APPROVED, auth.getName());
    }

    // Can this user manage THIS event? (object-level check)
    public boolean canManage(Authentication auth, Event event) {
        if (!isLoggedIn(auth)) return false;
        if (isAdmin(auth)) return true;
        Club club = event.getClub();
        return club.isApproved() && club.getCoordinator().getEmail().equals(auth.getName());
    }

    public void requireCanManage(Authentication auth, Event event) {
        if (!canManage(auth, event)) {
            throw new AccessDeniedException("You can't manage this event.");
        }
    }
}