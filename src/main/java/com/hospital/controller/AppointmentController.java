package com.hospital.controller;

import com.hospital.dto.AppointmentRequest;
import com.hospital.dto.AppointmentResponse;
import com.hospital.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    // booking
    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @PostMapping
    public AppointmentResponse book(@RequestBody AppointmentRequest req) {
        return appointmentService.book(req);
    }

    // legacy
    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @PostMapping("/book/{patientUsername}/{doctorUsername}")
    public AppointmentResponse bookLegacy(@RequestBody AppointmentRequest req) {
        return appointmentService.book(req);
    }

    // get by id
    @PreAuthorize("hasAnyRole('DOCTOR','PATIENT','ADMIN')")
    @GetMapping("/{id}")
    public AppointmentResponse getById(@PathVariable Long id) {
        return appointmentService.get(id);
    }

    // role-aware status update: both doctor and admin may call; service enforces allowed transitions
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @PutMapping("/{id}/status")
    public AppointmentResponse updateStatus(@PathVariable Long id, @RequestParam String status) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String callerRole = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(r -> r.startsWith("ROLE_"))
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("No role found"));

        // normalize to e.g. "DOCTOR" or "ADMIN"
        callerRole = callerRole.replace("ROLE_", "");

        return appointmentService.updateStatusWithRole(id, status.toUpperCase(), callerRole);
    }

    // cancel (currently allowed for PATIENT and ADMIN per your original controller)
    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @DeleteMapping("/{id}")
    public void cancel(@PathVariable Long id) {
        appointmentService.cancel(id);
    }

    // range (admin)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/range")
    public List<AppointmentResponse> getByDateRange(@RequestParam LocalDateTime start,
                                                    @RequestParam LocalDateTime end) {
        return appointmentService.listAllBetween(start, end);
    }

    // patient view
    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @GetMapping("/patient/{username}")
    public List<AppointmentResponse> myAppointments(@PathVariable String username) {
        return appointmentService.listForPatient(username);
    }

    // doctor schedule
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @GetMapping("/doctor/{username}")
    public List<AppointmentResponse> mySchedule(@PathVariable String username) {
        return appointmentService.listForDoctor(username);
    }

    // list all (for admin/nurse/doctor/patient depending on SecurityConfig)
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT','NURSE')")
    @GetMapping
    public List<AppointmentResponse> listAll() {
        return appointmentService.listAll();
    }

}
