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

/**
 * Production only: at startup, promotes the user whose email is in ADMIN_EMAIL
 * to ADMIN. The database is private, so this replaces "UPDATE in pgAdmin".
 */
@Component
@Profile("prod")
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final String adminEmail;

    public AdminBootstrap(UserRepository userRepository,
                          @Value("${app.admin-email:}") String adminEmail) {
        this.userRepository = userRepository;
        this.adminEmail = adminEmail.trim().toLowerCase();
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (adminEmail.isEmpty()) {
            return; // nothing configured
        }
        userRepository.findByEmail(adminEmail).ifPresentOrElse(
                user -> {
                    user.makeAdmin();
                    userRepository.save(user);
                    log.info("AdminBootstrap: {} is now ADMIN", adminEmail);
                },
                () -> log.warn("AdminBootstrap: no user with email {} - sign up first", adminEmail)
        );
    }
}