package com.campuscert.campuscert.service;

import com.campuscert.campuscert.dto.SignupForm;
import com.campuscert.campuscert.model.AppUser;
import com.campuscert.campuscert.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailDomainPolicy emailDomainPolicy;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       EmailDomainPolicy emailDomainPolicy) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailDomainPolicy = emailDomainPolicy;
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    // ---------- Public (anyone can sign up) ----------

    public boolean isEmailTaken(String email) {
        return userRepository.existsByEmail(normalizeEmail(email));
    }

    @Transactional
    public AppUser register(SignupForm form) {
        // Second lock: even if the controller check were skipped, the rule still holds
        if (!emailDomainPolicy.isAllowed(form.getEmail())) {
            throw new IllegalArgumentException("Please use your college email (" + emailDomainPolicy.describe() + ").");
        }
        String hash = passwordEncoder.encode(form.getPassword());
        AppUser user = new AppUser(form.getFullName().trim(), normalizeEmail(form.getEmail()), hash);
        return userRepository.save(user);
    }

    // ---------- Admin only ----------

    @PreAuthorize("hasRole('ADMIN')")
    public List<AppUser> findAllUsers() {
        return userRepository.findAllByOrderByCreatedAtAsc();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public AppUser makeAdmin(Long userId) {
        AppUser user = findUser(userId);
        user.makeAdmin();
        return user;   // no save() needed: dirty checking saves it at the end of the transaction
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public AppUser removeAdmin(Long userId, String currentUserEmail) {
        AppUser user = findUser(userId);
        if (user.getEmail().equals(currentUserEmail)) {
            throw new IllegalStateException("You can't remove your own admin role.");
        }
        // Safety net: never leave the college without an admin who can log in.
        // (Counts only ENABLED admins: the disabled "CampusCert System" account from V6 doesn't count.)
        if (user.isAdmin() && userRepository.countByRoleAndEnabledTrue(AppUser.ROLE_ADMIN) <= 1) {
            throw new IllegalStateException("This is the last admin. Make someone else an admin first.");
        }
        user.makeStudent();
        return user;
    }

    private AppUser findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }
}