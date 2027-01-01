package com.campuscert.campuscert.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Which email addresses may sign up.
 * Set ALLOWED_EMAIL_DOMAINS, e.g. "college.edu.in" or "college.edu.in,staff.college.edu.in".
 * Empty (the default) = anyone may sign up.
 */
@Component
public class EmailDomainPolicy {

    private final List<String> domains;

    public EmailDomainPolicy(@Value("${app.allowed-email-domains:}") String raw) {
        this.domains = Arrays.stream(raw.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .map(d -> d.startsWith("@") ? d.substring(1) : d)   // "@college.edu.in" works too
                .filter(d -> !d.isEmpty())
                .toList();
    }

    /** true when only some domains are allowed */
    public boolean isRestricted() {
        return !domains.isEmpty();
    }

    /** Is this email's domain on the list? (exact match: "evil-college.edu.in" is NOT allowed) */
    public boolean isAllowed(String email) {
        if (!isRestricted()) {
            return true;
        }
        if (email == null) {
            return false;
        }
        String e = email.trim().toLowerCase();
        int at = e.lastIndexOf('@');
        return at > 0 && domains.contains(e.substring(at + 1));
    }

    /** For messages, e.g. "@college.edu.in or @staff.college.edu.in" */
    public String describe() {
        return domains.stream().map(d -> "@" + d).collect(Collectors.joining(" or "));
    }
}