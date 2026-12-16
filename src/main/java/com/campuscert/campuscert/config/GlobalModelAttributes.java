package com.campuscert.campuscert.config;

import com.campuscert.campuscert.model.AppUser;
import com.campuscert.campuscert.repository.UserRepository;
import com.campuscert.campuscert.service.EventAccessService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserRepository userRepository;
    private final EventAccessService eventAccessService;

    public GlobalModelAttributes(UserRepository userRepository, EventAccessService eventAccessService) {
        this.userRepository = userRepository;
        this.eventAccessService = eventAccessService;
    }

    @ModelAttribute("currentUserName")
    public String currentUserName(Principal principal) {
        if (principal == null) {
            return null;
        }
        return userRepository.findByEmail(principal.getName())
                .map(AppUser::getFullName)
                .orElse(null);
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        return eventAccessService.isAdmin(SecurityContextHolder.getContext().getAuthentication());
    }

    // ${canManageEvents}: admins + coordinators of approved clubs
    @ModelAttribute("canManageEvents")
    public boolean canManageEvents() {
        return eventAccessService.canManageAnyEvents(SecurityContextHolder.getContext().getAuthentication());
    }
}