package com.hospital.service;

import com.hospital.dto.BillingRequest;
import com.hospital.dto.BillingResponse;
import com.hospital.entity.*;
import com.hospital.repository.BillingRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.entity.Billing.Status;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {  // 🔧 CHANGE: implements interface

    private final BillingRepository billingRepository;
    private final PatientRepository patientRepository;      // 🔧 CHANGE: use Patient, not User

    @Override
    @Transactional
    public BillingResponse addBill(BillingRequest req) {
        Patient patient = patientRepository.findByUserUsername(req.getPatientUsername())
                .orElseThrow(() -> new RuntimeException("Patient not found: " + req.getPatientUsername()));

        Billing b = Billing.builder()
                .patient(patient)
                .amount(req.getAmount())
                .description(req.getDescription())
                .status(req.getStatus() == null
                        ? Billing.Status.UNPAID
                        : Billing.Status.valueOf(req.getStatus().toUpperCase()))
                .build();

        b = billingRepository.save(b);
        return toResponse(b);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillingResponse> getBillsForPatient(String username) {
        Patient patient = patientRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Patient not found: " + username));

        return billingRepository.findByPatient(patient)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillingResponse> getAllBills() {
        return billingRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public void deleteBill(Long id) {
        billingRepository.deleteById(id);
    }

    @Override
    @Transactional
    public BillingResponse updateStatus(Long id, String status) {
        Billing b = billingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found: " + id));

        b.setStatus(Billing.Status.valueOf(status.toUpperCase()));
        b = billingRepository.save(b);
        return toResponse(b);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BillingResponse> getByStatus(String status) {
        Status st = Status.valueOf(status.toUpperCase());
        return billingRepository.findByStatus(st)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ---- mapper ----
    private BillingResponse toResponse(Billing b) {
        BillingResponse res = new BillingResponse();
        res.setBillId(b.getId());  // 🔧 CHANGE: entity field "id" maps to DTO "billId"
        res.setPatientUsername(b.getPatient().getUser().getUsername());
        res.setAmount(b.getAmount());
        res.setDescription(b.getDescription());
        res.setStatus(b.getStatus().name());
        res.setCreatedAt(b.getCreatedAt() != null ? b.getCreatedAt() : LocalDateTime.now());
        return res;
    }
    
    
}
