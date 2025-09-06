package com.hospital.controller;

import com.hospital.dto.BillingRequest;
import com.hospital.dto.BillingResponse;
import com.hospital.service.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/billing")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;

    // Admin + Nurse can add
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('NURSE')")
    public ResponseEntity<BillingResponse> addBill(@RequestBody BillingRequest request) {
        return ResponseEntity.ok(billingService.addBill(request));
    }

    // Patients get their own; Admin/Nurse/Doctor can also load via /all
    @GetMapping("/patient/{username}")
    @PreAuthorize("hasRole('PATIENT') or hasRole('ADMIN') or hasRole('DOCTOR') or hasRole('NURSE')")
    public ResponseEntity<List<BillingResponse>> getPatientBills(@PathVariable String username) {
        return ResponseEntity.ok(billingService.getBillsForPatient(username));
    }

    // Admin, Nurse, Doctor can read all
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR') or hasRole('NURSE')")
    public ResponseEntity<List<BillingResponse>> getAllBills() {
        return ResponseEntity.ok(billingService.getAllBills());
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR') or hasRole('NURSE')")
    public ResponseEntity<List<BillingResponse>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(billingService.getByStatus(status));
    }

    // Admin + Nurse can change status
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('NURSE')")
    public ResponseEntity<BillingResponse> updateStatus(@PathVariable Long id, @RequestBody BillingRequest request) {
        return ResponseEntity.ok(billingService.updateStatus(id, request.getStatus()));
    }

    // Only Admin can delete
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteBill(@PathVariable Long id) {
        billingService.deleteBill(id);
        return ResponseEntity.ok(Map.of("message", "Bill deleted successfully", "id", id.toString()));
    }
}
