package com.campuscert.campuscert.config;

import com.campuscert.campuscert.model.AppUser;
import com.campuscert.campuscert.repository.UserRepository;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserRepository userRepository;

    public GlobalModelAttributes(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Available in EVERY template as ${currentUserName} (null when logged out)
    @ModelAttribute("currentUserName")
    public String currentUserName(Principal principal) {
        if (principal == null) {
            return null;
        }
        return userRepository.findByEmail(principal.getName())
                .map(AppUser::getFullName)
                .orElse(null);
    }
}