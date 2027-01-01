package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.dto.SignupForm;
import com.campuscert.campuscert.service.EmailDomainPolicy;
import com.campuscert.campuscert.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;
    private final EmailDomainPolicy emailDomainPolicy;

    public AuthController(UserService userService, EmailDomainPolicy emailDomainPolicy) {
        this.userService = userService;
        this.emailDomainPolicy = emailDomainPolicy;
    }

    /** Shown as a hint under the email field; null when anyone may sign up */
    @ModelAttribute("allowedDomains")
    public String allowedDomains() {
        return emailDomainPolicy.isRestricted() ? emailDomainPolicy.describe() : null;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("signupForm", new SignupForm());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("signupForm") SignupForm form,
                         BindingResult result) {

        // Extra rules that annotations can't check
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords don't match");
        }
        if (form.getEmail() != null && !form.getEmail().isBlank()) {
            if (!emailDomainPolicy.isAllowed(form.getEmail())) {
                // Checked BEFORE "taken", so outsiders can't test which emails have accounts
                result.rejectValue("email", "domain",
                        "Please use your college email (" + emailDomainPolicy.describe() + ")");
            } else if (userService.isEmailTaken(form.getEmail())) {
                result.rejectValue("email", "taken", "An account with this email already exists");
            }
        }

        if (result.hasErrors()) {
            form.setPassword(null);          // never send passwords back to the page
            form.setConfirmPassword(null);
            return "signup";
        }

        userService.register(form);
        return "redirect:/login?registered";
    }
}