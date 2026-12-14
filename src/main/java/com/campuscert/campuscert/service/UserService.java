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

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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
        return user;   // no save() needed: see the explanation below
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public AppUser removeAdmin(Long userId, String currentUserEmail) {
        AppUser user = findUser(userId);
        if (user.getEmail().equals(currentUserEmail)) {
            throw new IllegalStateException("You can't remove your own admin role.");
        }
        user.makeStudent();
        return user;
    }

    private AppUser findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }
}