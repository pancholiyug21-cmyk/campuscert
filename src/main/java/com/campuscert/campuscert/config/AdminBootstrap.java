package com.campuscert.campuscert.config;

import com.campuscert.campuscert.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * Production only: at startup, promotes every user whose email is listed in
 * ADMIN_EMAIL (comma-separated) to ADMIN. The database is private, so this
 * replaces "UPDATE in pgAdmin". It only ADDS admins; it never removes any.
 */
@Component
@Profile("prod")
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final List<String> adminEmails;

    public AdminBootstrap(UserRepository userRepository,
                          @Value("${app.admin-email:}") String adminEmail) {
        this.userRepository = userRepository;
        this.adminEmails = Arrays.stream(adminEmail.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(e -> !e.isEmpty())
                .distinct()
                .toList();
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (String email : adminEmails) {
            userRepository.findByEmail(email).ifPresentOrElse(
                    user -> {
                        user.makeAdmin();
                        userRepository.save(user);
                        log.info("AdminBootstrap: {} is now ADMIN", email);
                    },
                    () -> log.warn("AdminBootstrap: no user with email {} - sign up first", email)
            );
        }
    }
}