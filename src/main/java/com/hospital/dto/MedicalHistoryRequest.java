package com.hospital.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MedicalHistoryRequest {
    private String illness;
    private String allergies;
    private String medications;
    private String notes;
    @JsonProperty("patientUsername")
    private String patientUsername; // input for doctor/nurse
}
