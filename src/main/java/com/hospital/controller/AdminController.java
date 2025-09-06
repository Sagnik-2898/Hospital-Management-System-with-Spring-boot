package com.hospital.controller;

import com.hospital.dto.RegisterRequest;
import com.hospital.dto.UserResponse;
import com.hospital.entity.*;
import com.hospital.repository.*;
import com.hospital.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final NurseRepository nurseRepository;
    private final PatientRepository patientRepository;
    private final BillingRepository billingRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalHistoryRepository medicalHistoryRepository; // ✅ new
    private final AuthService authService;

    // -------------------------
    // Create admin
    // -------------------------
    @PostMapping("/create-admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> createAdmin(@RequestBody RegisterRequest req) {
        String msg = authService.registerAdmin(req); // role forced to ADMIN internally
        return ResponseEntity.ok(Map.of("message", msg));
    }

    // -------------------------
    // Delete any user (clean up dependencies first)
    // -------------------------
    @DeleteMapping("/delete-user/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
        }

        User user = userOpt.get();

        try {
            switch (user.getRole()) {
                case DOCTOR -> doctorRepository.findByUserId(id).ifPresent(doctor -> {
                    // delete appointments first (FK -> appointment.doctor_id)
                    var appts = appointmentRepository.findByDoctor(doctor);
                    if (!appts.isEmpty()) appointmentRepository.deleteAll(appts);

                    // then delete the doctor profile
                    doctorRepository.delete(doctor);
                });

                case PATIENT -> patientRepository.findByUserId(id).ifPresent(patient -> {
                    // delete appointments first (FK -> appointment.patient_id)
                    var appts = appointmentRepository.findByPatient(patient);
                    if (!appts.isEmpty()) appointmentRepository.deleteAll(appts);

                    // delete billing rows (FK -> billing.patient_id)
                    billingRepository.deleteAllByPatient(patient);

                    // then delete the patient profile
                    patientRepository.delete(patient);
                });

                case NURSE -> nurseRepository.findByUserId(id)
                        .ifPresent(nurseRepository::delete);

                case ADMIN -> {
                    // nothing extra
                }
            }

            // ✅ clear medical history rows tied to this user (FK -> medical_history.user_id)
            medicalHistoryRepository.deleteByUserId(id);

            // finally delete the user row
            userRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));

        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.status(409).body(Map.of(
                "error", "Delete blocked by linked records. Remove related data first.",
                "details", ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage()
            ));
        }
    }

    // -------------------------
    // Delete single billing record
    // -------------------------
    @DeleteMapping("/delete-billing/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteBilling(@PathVariable Long id) {
        if (!billingRepository.existsById(id)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Billing not found"));
        }
        billingRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Billing record deleted successfully"));
    }

    // -------------------------
    // Lists (include fullName where applicable)
    // -------------------------
    @GetMapping("/users/admins")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAdmins() {
        return ResponseEntity.ok(filterByRoleWithFullName(User.Role.ADMIN));
    }

    @GetMapping("/users/doctors")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getDoctors() {
        return ResponseEntity.ok(filterByRoleWithFullName(User.Role.DOCTOR));
    }

    @GetMapping("/users/nurses")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getNurses() {
        return ResponseEntity.ok(filterByRoleWithFullName(User.Role.NURSE));
    }

    @GetMapping("/users/patients")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getPatients() {
        return ResponseEntity.ok(filterByRoleWithFullName(User.Role.PATIENT));
    }

    // Helper: map Users to DTO including fullName from the right profile table
    private List<UserResponse> filterByRoleWithFullName(User.Role role) {
        return userRepository.findAll().stream()
            .filter(u -> u.getRole() == role)
            .map(u -> {
                String fullName = null;
                switch (role) {
                    case DOCTOR ->
                        fullName = doctorRepository.findByUserId(u.getId())
                            .map(Doctor::getFullName).orElse(null);
                    case NURSE ->
                        fullName = nurseRepository.findByUserId(u.getId())
                            .map(Nurse::getFullName).orElse(null);
                    case PATIENT ->
                        fullName = patientRepository.findByUserId(u.getId())
                            .map(Patient::getFullName).orElse(null);
                    case ADMIN -> fullName = null;
                }
                return UserResponse.fromEntity(u, fullName);
            })
            .collect(Collectors.toList());
    }
}
