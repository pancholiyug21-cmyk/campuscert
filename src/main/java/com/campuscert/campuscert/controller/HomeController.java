package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.repository.EventRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;

@Controller
public class HomeController {

    private final EventRepository eventRepository;

    public HomeController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("appName", "CampusCert");

        // The next 3 upcoming published events
        var upcoming = eventRepository.searchPublished(
                        LocalDateTime.now(), LocalDateTime.of(9999, 12, 31, 23, 59),
                        "", "", Sort.by("startAt").ascending())
                .stream().limit(3).toList();
        model.addAttribute("upcomingEvents", upcoming);
        return "index";
    }
}