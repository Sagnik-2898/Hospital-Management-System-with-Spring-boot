package com.hospital.controller;

import com.hospital.dto.MedicalHistoryRequest;
import com.hospital.dto.MedicalHistoryResponse;
import com.hospital.service.MedicalHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/medical-history")
@RequiredArgsConstructor
public class MedicalHistoryController {

    private final MedicalHistoryService service;

    // 🔹 Add new record (Admin, Doctor, Nurse)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR') or hasRole('NURSE')")
    public ResponseEntity<MedicalHistoryResponse> addHistory(@RequestBody MedicalHistoryRequest request) {
        return ResponseEntity.ok(service.addHistory(request));
    }

    // 🔹 Get patient-specific history
    @GetMapping("/patient/{username}")
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR') or hasRole('NURSE') or hasRole('ADMIN')")
    public ResponseEntity<List<MedicalHistoryResponse>> getPatientHistory(@PathVariable String username) {
        return ResponseEntity.ok(service.getPatientHistory(username));
    }

    // 🔹 Get all history
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR') or hasRole('NURSE')")
    public ResponseEntity<List<MedicalHistoryResponse>> getAllHistory() {
        return ResponseEntity.ok(service.getAllHistory());
    }

    // 🔹 Delete by ID
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR') or hasRole('NURSE')")
    public ResponseEntity<String> deleteHistory(@PathVariable Long id) {
        service.deleteHistory(id);
        return ResponseEntity.ok("Medical history deleted successfully (id=" + id + ")");
    }

    // -------------------------
    // 🔎 Search Endpoints
    // -------------------------

    @GetMapping("/search/username/{username}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR') or hasRole('NURSE')")
    public ResponseEntity<List<MedicalHistoryResponse>> searchByUsername(@PathVariable String username) {
        return ResponseEntity.ok(service.searchByUsername(username));
    }

    @GetMapping("/search/illness/{illness}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR') or hasRole('NURSE')")
    public ResponseEntity<List<MedicalHistoryResponse>> searchByIllness(@PathVariable String illness) {
        return ResponseEntity.ok(service.searchByIllness(illness));
    }

    @GetMapping("/search/date/{date}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR') or hasRole('NURSE')")
    public ResponseEntity<List<MedicalHistoryResponse>> searchByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(
                service.searchByDate(date.atStartOfDay(), date.atTime(23, 59, 59))
        );
    }
}
