// src/main/java/com/hospital/dto/BillingRequest.java
package com.hospital.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class BillingRequest {
    @JsonProperty("patientUsername")
    private String patientUsername; // 🔎 we'll resolve to Patient via PatientRepository
    private double amount;
    private String description;
    private String status;          // "PAID" | "UNPAID" (optional)
}
