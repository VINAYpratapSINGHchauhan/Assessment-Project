package com.CampusFlow.CampusFlow.controller;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.CampusFlow.CampusFlow.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/admin")
    public Map<String, Object> getAdminDashboard() {
        return dashboardService.getAdminDashboard();
    }

    @GetMapping("/faculty")
    public Map<String, Object> getFacultyDashboard() {
        return dashboardService.getFacultyDashboard();
    }

    @GetMapping("/student")
    public Map<String, Object> getStudentDashboard() {
        return dashboardService.getStudentDashboard();
    }
}