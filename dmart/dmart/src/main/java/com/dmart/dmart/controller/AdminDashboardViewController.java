package com.dmart.dmart.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminDashboardViewController {

    @GetMapping("/admin-dashboard.html")
    public String dashboardPage() {
        return "admin-dashboard";
    }
}