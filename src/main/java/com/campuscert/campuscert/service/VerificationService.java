package com.campuscert.campuscert.service;

import com.campuscert.campuscert.model.Certificate;
import com.campuscert.campuscert.model.VerificationLog;
import com.campuscert.campuscert.repository.CertificateRepository;
import com.campuscert.campuscert.repository.VerificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class VerificationService {

    private static final Logger log = LoggerFactory.getLogger(VerificationService.class);

    private final CertificateRepository certificateRepository;
    private final VerificationLogRepository verificationLogRepository;
    private final EventAccessService access;

    public VerificationService(CertificateRepository certificateRepository,
                               VerificationLogRepository verificationLogRepository,
                               EventAccessService access) {
        this.certificateRepository = certificateRepository;
        this.verificationLogRepository = verificationLogRepository;
        this.access = access;
    }

    // Looks up a certificate AND records the verification
    @Transactional
    public Optional<Certificate> verify(String rawCode, Authentication auth) {
        String code = CertificateService.normalizeCode(rawCode);
        Optional<Certificate> found = certificateRepository.findByCodeWithOwner(code);

        // The owner looking at their own certificate doesn't count as a "verification"
        boolean viewerIsOwner = found.isPresent()
                && access.isLoggedIn(auth)
                && found.get().getRegistration().getUser().getEmail().equals(auth.getName());

        if (!viewerIsOwner) {
            String result = found
                    .map(c -> c.isRevoked() ? VerificationLog.REVOKED : VerificationLog.GENUINE)
                    .orElse(VerificationLog.NOT_FOUND);

            String codeToStore = code.length() > 40 ? code.substring(0, 40) : code;
            verificationLogRepository.save(new VerificationLog(found.orElse(null), codeToStore, result));

            if (VerificationLog.NOT_FOUND.equals(result)) {
                log.warn("Verification failed: unknown code '{}'", codeToStore);
            } else {
                log.info("Certificate {} verified: {}", code, result);
            }
        }
        return found;
    }
}