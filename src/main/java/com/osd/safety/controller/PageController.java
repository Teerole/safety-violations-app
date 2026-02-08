package com.osd.safety.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for serving Thymeleaf HTML pages.
 * All API endpoints are handled by REST controllers.
 */
@Controller
public class PageController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/violations")
    public String violations() {
        return "violations";
    }

    @GetMapping("/violations/new")
    public String newViolation() {
        return "violations";
    }

    @GetMapping("/checklists")
    public String checklists() {
        return "checklists";
    }

    @GetMapping("/safety")
    public String safety() {
        return "safety";
    }

    @GetMapping("/safety/timer")
    public String safetyTimer() {
        return "safety";
    }

    @GetMapping("/services")
    public String services() {
        return "index";
    }

    @GetMapping("/news")
    public String news() {
        return "index";
    }

    @GetMapping("/reference")
    public String reference() {
        return "index";
    }

    @GetMapping("/profile")
    public String profile() {
        return "index";
    }

    @GetMapping("/requests")
    public String requests() {
        return "index";
    }

    @GetMapping("/messages")
    public String messages() {
        return "index";
    }

    // Admin pages
    @GetMapping("/admin/users")
    public String adminUsers() {
        return "dashboard";
    }

    @GetMapping("/admin/violations")
    public String adminViolations() {
        return "dashboard";
    }

    @GetMapping("/admin/requests")
    public String adminRequests() {
        return "dashboard";
    }

    @GetMapping("/admin/safety")
    public String adminSafety() {
        return "dashboard";
    }

    @GetMapping("/admin/services")
    public String adminServices() {
        return "dashboard";
    }

    @GetMapping("/admin/news")
    public String adminNews() {
        return "dashboard";
    }

    @GetMapping("/admin/analytics")
    public String adminAnalytics() {
        return "dashboard";
    }

    @GetMapping("/admin/settings")
    public String adminSettings() {
        return "dashboard";
    }
}
