package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.model.Certificate;
import com.campuscert.campuscert.repository.CertificateRepository;
import com.campuscert.campuscert.service.CertificatePdfService;
import com.campuscert.campuscert.service.CertificateService;
import com.campuscert.campuscert.service.EventAccessService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

@Controller
public class CertificateController {

    private final CertificateService certificateService;
    private final CertificateRepository certificateRepository;
    private final CertificatePdfService pdfService;
    private final EventAccessService access;
    private final String baseUrl;

    public CertificateController(CertificateService certificateService,
                                 CertificateRepository certificateRepository,
                                 CertificatePdfService pdfService,
                                 EventAccessService access,
                                 @Value("${app.base-url}") String baseUrl) {
        this.certificateService = certificateService;
        this.certificateRepository = certificateRepository;
        this.pdfService = pdfService;
        this.access = access;
        this.baseUrl = baseUrl;
    }
    // GET /certificates → the logged-in user's certificates
    @GetMapping("/certificates")
    public String myCertificates(Model model, Authentication auth) {
        model.addAttribute("certificates", certificateRepository.findAllForUser(auth.getName()));
        return "my-certificates";
    }

    // POST /events/5/certificates/issue
    @PostMapping("/events/{id}/certificates/issue")
    public String issue(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            int count = certificateService.issueForEvent(id, auth);
            if (count == 0) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "No new certificates: everyone who checked in already has one.");
            } else {
                redirectAttributes.addFlashAttribute("successMessage",
                        count + (count == 1 ? " certificate" : " certificates") + " issued 🏅");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/events/" + id;
    }

    // GET /certificates/3/pdf → the PDF itself
    @GetMapping("/certificates/{id}/pdf")
    public ResponseEntity<byte[]> download(@PathVariable Long id, Authentication auth) {
        Certificate certificate = certificateRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // The certificate's owner, or whoever manages that event (or an admin)
        boolean isOwner = certificate.getRegistration().getUser().getEmail().equals(auth.getName());
        boolean canManage = access.canManage(auth, certificate.getRegistration().getEvent());
        if (!isOwner && !canManage) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (certificate.isRevoked() && !canManage) {
            throw new ResponseStatusException(HttpStatus.GONE, "This certificate has been revoked.");
        }

        String verifyUrl = baseUrl + "/verify/" + certificate.getCode();
        byte[] pdf = pdfService.generate(certificate, verifyUrl);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + certificate.getCode() + ".pdf\"")
                .body(pdf);
    }
}