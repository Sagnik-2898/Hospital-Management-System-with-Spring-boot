package com.hospital.repository;

import com.hospital.entity.Billing;
import com.hospital.entity.Patient;
import com.hospital.entity.Billing.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillingRepository extends JpaRepository<Billing, Long> {
    List<Billing> findByPatient(Patient patient);   // 🔧 CHANGE: matches patient_id
    List<Billing> findByStatus(Status status);      // optional helper (UNPAID, etc.)
    void deleteAllByPatient(Patient patient);
}
