package com.hospital.controller;

import com.hospital.dto.DoctorResponse;
import com.hospital.dto.PatientResponse;
import com.hospital.dto.UpdateDoctorProfileRequest;
import com.hospital.entity.Doctor;
import com.hospital.entity.User;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
@Slf4j
public class DoctorController {

    private final DoctorService doctorService;
    private final PatientService patientService;

    // ---- Helper: current username from security context
    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null) ? auth.getName() : null;
    }

    // ✅ Doctor: view all patients
    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/patients")
    public List<PatientResponse> getAllPatients() {
        return patientService.getAll()
                .stream()
                .map(PatientResponse::fromEntity)
                .toList();
    }

    // ✅ Doctor: my profile (NEW - preferred by frontend)
    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/me")
    public DoctorResponse me() {
        String username = currentUsername();
        return doctorService.getByUsername(username)
                .map(DoctorResponse::fromEntity)
                .orElseThrow(() -> new RuntimeException("Doctor not found: " + username));
    }

    // ✅ Doctor: update my profile (NEW - preferred by frontend)
    @PreAuthorize("hasRole('DOCTOR')")
    @PutMapping("/me")
    public DoctorResponse updateMe(@RequestBody UpdateDoctorProfileRequest req) {
        String username = currentUsername();
        Doctor d = doctorService.getByUsername(username)
                .orElseThrow(() -> new RuntimeException("Doctor not found: " + username));

        // update only allowed fields
        if (req.getFullName() != null)        d.setFullName(req.getFullName());
        if (req.getSpecialization() != null)  d.setSpecialization(req.getSpecialization());
        if (req.getContact() != null)         d.setContact(req.getContact());
        if (req.getAvailability() != null)    d.setAvailability(req.getAvailability());

        Doctor saved = doctorService.save(d);
        return DoctorResponse.fromEntity(saved);
    }

    // ---- Existing endpoints kept for backward compatibility ----

    // (Existing) Doctor: view profile by username
    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/profile/{username}")
    public DoctorResponse getProfile(@PathVariable String username) {
        return doctorService.getByUsername(username)
                .map(DoctorResponse::fromEntity)
                .orElseThrow(() -> new RuntimeException("Doctor not found: " + username));
    }

    // (Existing) Doctor: update profile by id (kept; but prefer /doctor/me)
    @PreAuthorize("hasRole('DOCTOR')")
    @PutMapping("/profile/{id}")
    public Doctor updateProfile(@PathVariable Long id, @RequestBody Doctor doctor) {
        doctor.setId(id);
        return doctorService.save(doctor);
    }

    // (Existing) Admin: view all doctors
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public List<DoctorResponse> getAll() {
        return doctorService.getAll()
                .stream()
                .map(DoctorResponse::fromEntity)
                .toList();
    }

    // (Existing) Admin: delete doctor
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        doctorService.delete(id);
    }
}
