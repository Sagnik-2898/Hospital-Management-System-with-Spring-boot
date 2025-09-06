package com.hospital.controller;

import com.hospital.dto.NurseResponse;
import com.hospital.dto.PatientResponse;
import com.hospital.entity.Nurse;
import com.hospital.repository.NurseRepository;
import com.hospital.service.NurseService;
import com.hospital.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/nurse")
@RequiredArgsConstructor
@Slf4j
public class NurseController {

    private final NurseService nurseService;
    private final PatientService patientService;
    private final NurseRepository nurseRepository;

    // ✅ Nurse: view all patients
    @PreAuthorize("hasRole('NURSE')")
    @GetMapping("/patients")
    public List<PatientResponse> getAllPatients() {
        return patientService.getAll()
                .stream()
                .map(PatientResponse::fromEntity)
                .toList();
    }

    // ✅ Nurse: view profile (auto-creates profile if missing)
    @PreAuthorize("hasRole('NURSE')")
    @GetMapping("/profile/{username}")
    public NurseResponse getProfile(@PathVariable String username) {
        return NurseResponse.fromEntity(nurseService.getOrCreateByUsername(username));
    }

    // ✅ Nurse: update profile (safe update)
    @PreAuthorize("hasRole('NURSE')")
    @PutMapping("/profile/{id}")
    public Nurse updateProfile(@PathVariable Long id, @RequestBody Nurse incoming) {
        Nurse existing = nurseRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Nurse not found: " + id));

        // copy ONLY editable fields (you said no contact for nurse)
        existing.setFullName(incoming.getFullName());
        existing.setDepartment(incoming.getDepartment());
        existing.setShift(incoming.getShift());
        // do NOT modify existing.setUser(...)

        return nurseService.save(existing);
    }

    // ✅ Admin: view all nurses
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public List<NurseResponse> getAll() {
        return nurseService.getAll()
                .stream()
                .map(NurseResponse::fromEntity)
                .toList();
    }

    // ✅ Admin: delete nurse
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        nurseService.delete(id);
    }
}
