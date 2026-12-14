package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.dto.ClubForm;
import com.campuscert.campuscert.service.ClubService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/clubs")
public class ClubController {

    private final ClubService clubService;

    public ClubController(ClubService clubService) {
        this.clubService = clubService;
    }

    // GET /clubs → public list of approved clubs
    @GetMapping
    public String listClubs(Model model) {
        model.addAttribute("clubs", clubService.approvedClubs());
        return "clubs";
    }

    // GET /clubs/new → "Start a club" form (login required)
    @GetMapping("/new")
    public String showRequestForm(Model model) {
        model.addAttribute("clubForm", new ClubForm());
        return "club-form";
    }

    // POST /clubs → save the request as PENDING
    @PostMapping
    public String requestClub(@Valid @ModelAttribute("clubForm") ClubForm form,
                              BindingResult result,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {

        if (form.getName() != null && !form.getName().isBlank() && clubService.isNameTaken(form.getName())) {
            result.rejectValue("name", "taken", "A club with this name already exists");
        }
        if (result.hasErrors()) {
            return "club-form";
        }

        clubService.requestClub(form, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage",
                "Request sent! An admin will review your club soon.");
        return "redirect:/clubs/mine";
    }

    // GET /clubs/mine → the logged-in user's club requests
    @GetMapping("/mine")
    public String myClubs(Model model, Principal principal) {
        model.addAttribute("clubs", clubService.myClubs(principal.getName()));
        return "my-clubs";
    }
}