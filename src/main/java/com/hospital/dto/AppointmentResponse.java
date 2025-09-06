package com.hospital.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AppointmentResponse {
    private Long id;
    private String patientUsername;
    private String doctorUsername;
    private LocalDateTime appointmentDateTime;
    private String status;       // REQUESTED / APPROVED / CANCELLED / COMPLETED
    private String notes;
    private LocalDateTime createdAt;

    private boolean canPatientCancel;
}
