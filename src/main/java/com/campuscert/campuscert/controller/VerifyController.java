package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.model.Certificate;
import com.campuscert.campuscert.service.CertificateService;
import com.campuscert.campuscert.service.VerificationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/verify")
public class VerifyController {

    private final CertificateService certificateService;
    private final VerificationService verificationService;

    public VerifyController(CertificateService certificateService, VerificationService verificationService) {
        this.certificateService = certificateService;
        this.verificationService = verificationService;
    }

    // GET /verify → the "enter a code" form
    // GET /verify?code=7kq2xm → redirect to the clean URL /verify/CERT-7KQ2XM
    @GetMapping
    public String verifyForm(@RequestParam(required = false) String code) {
        if (code != null && !code.isBlank()) {
            String clean = CertificateService.normalizeCode(code);
            return "redirect:/verify/" + UriUtils.encodePathSegment(clean, StandardCharsets.UTF_8);
        }
        return "verify";
    }

    // GET /verify/CERT-7KQ2XM → the result page (what the QR code opens)
    @GetMapping("/{code}")
    public String verifyResult(@PathVariable String code, Model model, Authentication auth) {
        String clean = CertificateService.normalizeCode(code);
        model.addAttribute("code", clean);
        verificationService.verify(clean, auth)
                .ifPresent(c -> model.addAttribute("certificate", c));
        return "verify-result";
    }

    // POST /verify/CERT-7KQ2XM/revoke → admins only
    @PostMapping("/{code}/revoke")
    public String revoke(@PathVariable String code, @RequestParam String reason,
                         RedirectAttributes redirectAttributes) {
        try {
            Certificate certificate = certificateService.revoke(code, reason);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Certificate " + certificate.getCode() + " has been revoked.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/verify/" + UriUtils.encodePathSegment(
                CertificateService.normalizeCode(code), StandardCharsets.UTF_8);
    }
}