package com.hospital.dto;

import lombok.Data;

@Data
public class UpdateNurseProfileRequest {
    private String fullName;
    private String contact;
    private String shift;
}
	