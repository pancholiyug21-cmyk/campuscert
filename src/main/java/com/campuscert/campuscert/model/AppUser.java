package com.campuscert.campuscert.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "app_user")
public class AppUser {

    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_ADMIN = "ADMIN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String email;
    private String passwordHash;
    private String role;
    private boolean enabled;

    // Filled in by the database (DEFAULT NOW()); Java only reads it
    @Column(insertable = false, updatable = false)
    private LocalDateTime createdAt;

    protected AppUser() {}

    public AppUser(String fullName, String email, String passwordHash) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = ROLE_STUDENT;
        this.enabled = true;
    }

    public void makeAdmin()   { this.role = ROLE_ADMIN; }
    public void makeStudent() { this.role = ROLE_STUDENT; }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public boolean isAdmin() { return ROLE_ADMIN.equals(role); }
}