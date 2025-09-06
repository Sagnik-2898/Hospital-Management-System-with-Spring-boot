package com.hospital.dto;

import com.hospital.entity.Nurse;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NurseResponse {
    private Long id;
    private String fullName;
    private String department;
    private String shift;
    private String username;

    public static NurseResponse fromEntity(Nurse n) {
        return NurseResponse.builder()
                .id(n.getId())
                .fullName(n.getFullName())
                .department(n.getDepartment())
                .shift(n.getShift())
                .username(n.getUser() != null ? n.getUser().getUsername() : null)
                .build();
    }
}
