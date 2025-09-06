package com.hospital.service;

import com.hospital.dto.AppointmentRequest;
import com.hospital.dto.AppointmentResponse;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Transactional
    public AppointmentResponse book(AppointmentRequest req) {
        Patient patient = patientRepository.findByUserUsername(req.getPatientUsername())
                .orElseThrow(() -> new NoSuchElementException("Patient not found: " + req.getPatientUsername()));
        Doctor doctor = doctorRepository.findByUserUsername(req.getDoctorUsername())
                .orElseThrow(() -> new NoSuchElementException("Doctor not found: " + req.getDoctorUsername()));

        Appointment appt = new Appointment();
        appt.setPatient(patient);
        appt.setDoctor(doctor);
        appt.setAppointmentDate(req.getAppointmentDateTime());
        appt.setStatus("REQUESTED");
        appt.setNotes(req.getNotes());
        appt.setCreatedAt(LocalDateTime.now());

        appt = appointmentRepository.save(appt);
        return toDto(appt);
    }

    @Transactional(readOnly = true)
    public AppointmentResponse get(Long id) {
        return appointmentRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found: " + id));
    }

    // kept for compatibility (not role-aware)
    @Transactional
    public AppointmentResponse updateStatus(Long id, String status) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found: " + id));
        appt.setStatus(status);
        return toDto(appointmentRepository.save(appt));
    }

    @Transactional
    public void cancel(Long id) {
        appointmentRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listForPatient(String username) {
        Patient p = patientRepository.findByUserUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Patient not found: " + username));
        return appointmentRepository.findByPatient(p).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listForDoctor(String username) {
        Doctor d = doctorRepository.findByUserUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Doctor not found: " + username));
        return appointmentRepository.findByDoctor(d).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listAllBetween(LocalDateTime start, LocalDateTime end) {
        return appointmentRepository.findByAppointmentDateBetween(start, end).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listAll() {
        return appointmentRepository.findAll().stream().map(this::toDto).toList();
    }

    /**
     * Role-aware status update:
     * - DOCTOR: only REQUESTED -> APPROVED or REQUESTED -> CANCELLED
     * - ADMIN: can CANCEL any appointment; can mark APPROVED -> COMPLETED
     */
    @Transactional
    public AppointmentResponse updateStatusWithRole(Long id, String requestedStatus, String callerRole) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found: " + id));

        String current = appt.getStatus() == null ? "" : appt.getStatus().toUpperCase();

        // Normalize synonyms
        if ("DONE".equalsIgnoreCase(requestedStatus)) requestedStatus = "COMPLETED";
        requestedStatus = requestedStatus.toUpperCase();

        // DOCTOR rules: only act on initial REQUESTED
        if ("DOCTOR".equalsIgnoreCase(callerRole)) {
            if ("REQUESTED".equals(current) &&
                    ("APPROVED".equals(requestedStatus) || "CANCELLED".equals(requestedStatus))) {

                appt.setStatus(requestedStatus);
                return toDto(appointmentRepository.save(appt));
            } else {
                throw new AccessDeniedException("Doctor cannot change status from " + current + " to " + requestedStatus);
            }
        }

        // ADMIN rules
        if ("ADMIN".equalsIgnoreCase(callerRole)) {
            // Admin can cancel any appointment
            if ("CANCELLED".equals(requestedStatus)) {
                appt.setStatus("CANCELLED");
                return toDto(appointmentRepository.save(appt));
            }
            // Admin can mark completed but only if appointment is already APPROVED
            if ("COMPLETED".equals(requestedStatus)) {
                if ("APPROVED".equals(current)) {
                    appt.setStatus("COMPLETED");
                    return toDto(appointmentRepository.save(appt));
                } else {
                    throw new AccessDeniedException("Appointment must be APPROVED before marking COMPLETED (current=" + current + ")");
                }
            }

            // disallow other admin transitions by default
            throw new AccessDeniedException("Admin cannot change status from " + current + " to " + requestedStatus);
        }

        // fallback
        throw new AccessDeniedException("Insufficient privileges to change status");
    }

    /**
     * Convert entity -> DTO and compute canPatientCancel using the current authenticated user.
     */
    private AppointmentResponse toDto(Appointment a) {
        String patientUsername = a.getPatient().getUser().getUsername();
        String doctorUsername = a.getDoctor().getUser().getUsername();

        // Determine current authenticated username (if any)
        String currentUser = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            // auth.getName() typically returns username
            currentUser = auth.getName();
        }

        boolean canCancel = false;
        String status = a.getStatus() == null ? "" : a.getStatus().toUpperCase();
        if (currentUser != null && currentUser.equals(patientUsername)) {
            // allow patient cancel if not already cancelled or completed
            if (!"CANCELLED".equals(status) && !"COMPLETED".equals(status)) {
                canCancel = true;
            }
        }

        return AppointmentResponse.builder()
                .id(a.getId())
                .patientUsername(patientUsername)
                .doctorUsername(doctorUsername)
                .appointmentDateTime(a.getAppointmentDate())
                .status(a.getStatus())
                .notes(a.getNotes())
                .createdAt(a.getCreatedAt())
                .canPatientCancel(canCancel)
                .build();
    }
}
