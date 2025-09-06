package com.hospital.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    // other dashboards you already render this way
    @GetMapping({"/", "/index"})
    public String index() { return "index"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String register() { return "register"; }

    @GetMapping("/admin-dashboard")
    public String adminDashboard() { return "admin-dashboard"; }

    @GetMapping("/doctor-dashboard")
    public String doctorDashboard() { return "doctor-dashboard"; }

    @GetMapping("/nurse-dashboard")
    public String nurseDashboard() { return "nurse-dashboard"; }

    @GetMapping("/patient-dashboard")
    public String patientDashboard() { return "patient-dashboard"; }

    // ✅ NEW: render templates/billing.html
    @GetMapping("/billing")
    public String billing() { return "billing"; }

    // (if you already have medical history page)
    @GetMapping("/medical-history")
    public String medicalHistory() { return "medical-history"; }
    
    @GetMapping({"/appointments"})
    public String appointmentsPage() {
        return "appointments"; // resolves to templates/appointments.html
    }
}
