package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.model.AppUser;
import com.campuscert.campuscert.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String listUsers(Model model, Principal principal) {
        model.addAttribute("users", userService.findAllUsers());
        model.addAttribute("currentEmail", principal.getName());
        return "admin-users";
    }

    @PostMapping("/{id}/make-admin")
    public String makeAdmin(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            AppUser user = userService.makeAdmin(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    user.getFullName() + " is now an admin. They need to log out and back in.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/remove-admin")
    public String removeAdmin(@PathVariable Long id, Principal principal,
                              RedirectAttributes redirectAttributes) {
        try {
            AppUser user = userService.removeAdmin(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    user.getFullName() + " is now a student.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}