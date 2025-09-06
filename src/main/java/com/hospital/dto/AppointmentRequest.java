package com.hospital.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentRequest {
    private String patientUsername;   // patient booking (PATIENT role will send their own)
    private String doctorUsername;    // doctor to visit
    private LocalDateTime appointmentDateTime;
    private String notes;             // optional reason/notes
}
