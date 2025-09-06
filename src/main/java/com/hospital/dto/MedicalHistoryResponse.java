package com.hospital.dto;

import lombok.*;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistoryResponse {
    @JsonProperty("historyId") 
    private Long historyId;
    private String illness;
    private String allergies;
    private String medications;
    private String notes;
    @JsonProperty("createdAt")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonProperty("patientUsername") 
    private String patientUsername;
}
