package com.hospital.dto;

import com.hospital.entity.Patient;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientResponse {
    private Long id;
    private String fullName;
    private int age;
    private String gender;
    private String address;
    private String contact;
    private String username;

    public static PatientResponse fromEntity(Patient p) {
        return PatientResponse.builder()
                .id(p.getId())
                .fullName(p.getFullName())
                .age(p.getAge())
                .gender(p.getGender())
                .address(p.getAddress())
                .contact(p.getContact())
                .username(p.getUser() != null ? p.getUser().getUsername() : null)
                .build();
    }
}
