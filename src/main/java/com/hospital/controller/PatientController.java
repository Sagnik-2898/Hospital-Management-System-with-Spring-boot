package com.hospital.controller;

import com.hospital.dto.DoctorResponse;
import com.hospital.dto.PatientResponse;
import com.hospital.entity.Patient;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
@Slf4j
public class PatientController {

    private final PatientService patientService;
    private final DoctorService doctorService;

    // ✅ Patient: view all doctors
    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/doctors")
    public List<DoctorResponse> getAllDoctors() {
        return doctorService.getAll()
                .stream()
                .map(DoctorResponse::fromEntity)
                .toList();
    }

    // ✅ Patient: view own profile
    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/profile/{username}")
    public PatientResponse getProfile(@PathVariable String username) {
        return patientService.getByUsername(username)
                .map(PatientResponse::fromEntity)
                .orElseThrow(() -> new RuntimeException("Patient not found: " + username));
    }

    // ✅ Patient: update own profile
    @PreAuthorize("hasRole('PATIENT')")
    @PutMapping("/profile/{id}")
    public Patient updateProfile(@PathVariable Long id, @RequestBody Patient patient) {
        patient.setId(id);
        return patientService.save(patient);
    }

    // ✅ Admin: view all patients
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public List<PatientResponse> getAll() {
        return patientService.getAll()
                .stream()
                .map(PatientResponse::fromEntity)
                .toList();
    }

    // ✅ Admin: delete patient
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        patientService.delete(id);
    }
}
