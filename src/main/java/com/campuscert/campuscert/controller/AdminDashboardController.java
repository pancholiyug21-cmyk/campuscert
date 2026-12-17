package com.campuscert.campuscert.controller;

import com.campuscert.campuscert.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminDashboardController {

    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        DashboardService.ChartData chart = dashboardService.registrationsLast14Days();

        model.addAttribute("totals", dashboardService.totals());
        model.addAttribute("verifications", dashboardService.verificationBreakdown());
        model.addAttribute("eventStats", dashboardService.eventStats());
        model.addAttribute("topClubs", dashboardService.topClubs());
        model.addAttribute("chartLabels", chart.labels());
        model.addAttribute("chartValues", chart.values());
        model.addAttribute("recentRegistrations", dashboardService.recentRegistrations());
        model.addAttribute("recentVerifications", dashboardService.recentVerifications());
        return "admin-dashboard";
    }
}