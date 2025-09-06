package com.hospital.dto;

import lombok.Data;

@Data
public class UpdateDoctorProfileRequest {
    private String fullName;
    private String specialization;
    private String contact;
    private String availability;
}
