package com.campuscert.campuscert.service;

import com.campuscert.campuscert.dto.SignupForm;
import com.campuscert.campuscert.model.AppUser;
import com.campuscert.campuscert.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // "Rahul@Gmail.com " and "rahul@gmail.com" must be treated as the same email
    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    public boolean isEmailTaken(String email) {
        return userRepository.existsByEmail(normalizeEmail(email));
    }

    @Transactional
    public AppUser register(SignupForm form) {
        String hash = passwordEncoder.encode(form.getPassword());   // never store the real password
        AppUser user = new AppUser(form.getFullName().trim(), normalizeEmail(form.getEmail()), hash);
        return userRepository.save(user);
    }
}