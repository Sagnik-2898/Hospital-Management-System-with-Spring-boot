// src/test/java/com/hospital/service/BillingServiceTest.java
package com.hospital.service;

import com.hospital.dto.BillingRequest;
import com.hospital.dto.BillingResponse;
import com.hospital.entity.Billing;
import com.hospital.entity.Patient;
import com.hospital.entity.User;
import com.hospital.repository.BillingRepository;
import com.hospital.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    @Mock BillingRepository billingRepository;
    @Mock PatientRepository patientRepository;

    // 👇 IMPORTANT: this must be your concrete service class
    @InjectMocks BillingServiceImpl billingService;

    private Patient patient;

    @BeforeEach
    void setUp() {
        User u = new User();
        u.setId(1L);
        u.setUsername("alice");
        patient = new Patient();
        patient.setId(100L);
        patient.setFullName("Alice A");
        patient.setUser(u);
    }

    @Test
    void addBill_ok() {
        BillingRequest req = new BillingRequest();
        req.setPatientUsername("alice");
        req.setAmount(200.0);
        req.setDescription("Blood test");
        req.setStatus("UNPAID");

        when(patientRepository.findByUserUsername("alice")).thenReturn(Optional.of(patient));

        Billing saved = new Billing();
        saved.setId(10L);
        saved.setPatient(patient);
        saved.setAmount(200.0);
        saved.setDescription("Blood test");
        saved.setStatus(Billing.Status.UNPAID);  // ✅ FIX
        saved.setCreatedAt(LocalDateTime.now());


        when(billingRepository.save(any(Billing.class))).thenReturn(saved);

        BillingResponse resp = billingService.addBill(req);

        assertThat(resp.getBillId()).isEqualTo(10L);
        assertThat(resp.getPatientUsername()).isEqualTo("alice");
        assertThat(resp.getStatus()).isEqualTo("UNPAID");
    }

    @Test
    void getAllBills_ok() {
        Billing b = new Billing();
        b.setId(1L);
        b.setPatient(patient);
        b.setAmount(500.0);
        b.setDescription("X-Ray");
        b.setStatus(Billing.Status.UNPAID);

        b.setCreatedAt(LocalDateTime.now());

        when(billingRepository.findAll()).thenReturn(List.of(b));

        var list = billingService.getAllBills();

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getPatientUsername()).isEqualTo("alice");
        assertThat(list.get(0).getAmount()).isEqualTo(500.0);
    }
}
