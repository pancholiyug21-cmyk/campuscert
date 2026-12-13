package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.dto.SignupForm;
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

    public AuthController(UserService userService) {
        this.userService = userService;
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
        if (form.getEmail() != null && !form.getEmail().isBlank() && userService.isEmailTaken(form.getEmail())) {
            result.rejectValue("email", "taken", "An account with this email already exists");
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