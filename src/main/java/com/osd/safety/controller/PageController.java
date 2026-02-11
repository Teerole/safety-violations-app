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
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register-choice";
    }

    @GetMapping("/register/user")
    public String registerUser() {
        return "register-user";
    }

    @GetMapping("/register/specialist")
    public String registerSpecialist() {
        return "register-specialist";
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
        return "news";
    }

    @GetMapping("/reference")
    public String reference() {
        return "reference";
    }

    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }

    @GetMapping("/requests")
    public String requests() {
        return "requests";
    }

    @GetMapping("/messages")
    public String messages() {
        return "messages";
    }

    // Admin pages
    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin-dashboard";
    }

    @GetMapping("/admin/users")
    public String adminUsers() {
        return "users";
    }

    @GetMapping("/admin/violations")
    public String adminViolations() {
        return "admin-violations";
    }

    @GetMapping("/admin/requests")
    public String adminRequests() {
        return "admin-requests";
    }

    @GetMapping("/admin/safety")
    public String adminSafety() {
        return "admin-safety";
    }

    @GetMapping("/admin/services")
    public String adminServices() {
        return "admin-services";
    }

    @GetMapping("/admin/news")
    public String adminNews() {
        return "admin-news";
    }

    @GetMapping("/admin/analytics")
    public String adminAnalytics() {
        return "admin-analytics";
    }

    @GetMapping("/admin/settings")
    public String adminSettings() {
        return "admin-settings";
    }

    // Specialist pages
    @GetMapping("/specialist/dashboard")
    public String specialistDashboard() {
        return "specialist-dashboard";
    }

    @GetMapping("/specialist/violations")
    public String specialistViolations() {
        return "specialist-violations";
    }

    @GetMapping("/specialist/requests")
    public String specialistRequests() {
        return "specialist-requests";
    }

    @GetMapping("/specialist/safety")
    public String specialistSafety() {
        return "specialist-safety";
    }

    @GetMapping("/specialist/checklists")
    public String specialistChecklists() {
        return "specialist-checklists";
    }

    @GetMapping("/specialist/messages")
    public String specialistMessages() {
        return "specialist-messages";
    }

    @GetMapping("/specialist/analytics")
    public String specialistAnalytics() {
        return "specialist-analytics";
    }

    @GetMapping("/specialist/profile")
    public String specialistProfile() {
        return "specialist-profile";
    }
}
