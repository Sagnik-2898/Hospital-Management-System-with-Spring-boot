package com.hospital.dto;

import com.hospital.entity.Doctor;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorResponse {
    private Long id;
    private String fullName;
    private String specialization;
    private String contact;
    private String availability;
    private String username;

    public static DoctorResponse fromEntity(Doctor d) {
        return DoctorResponse.builder()
                .id(d.getId())
                .fullName(d.getFullName())
                .specialization(d.getSpecialization())
                .contact(d.getContact())
                .availability(d.getAvailability())
                .username(d.getUser() != null ? d.getUser().getUsername() : null)
                .build();
    }
}
