package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

    List<AppUser> findAllByOrderByCreatedAtAsc();

    // How many admins who can actually log in? (used by the last-admin safety net)
    long countByRoleAndEnabledTrue(String role);
}