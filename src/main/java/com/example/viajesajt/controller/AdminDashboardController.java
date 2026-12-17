package com.example.viajesajt.controller;

import com.example.viajesajt.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("kpi", dashboardService.obtenerResumen());
        model.addAttribute("nav", "dashboard");
        return "admin/dashboard";
    }
}
