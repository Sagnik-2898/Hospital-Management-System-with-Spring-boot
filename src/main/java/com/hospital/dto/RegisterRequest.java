package com.hospital.dto;

import com.hospital.entity.User;
import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private User.Role role;

    // For Doctor
    private String fullName;
    private String specialization;
    private String contact;
    private String availability;

    // For Nurse
    private String department;
    private String shift;

    // For Patient
    private Integer age;
    private String gender;
    private String address;
}
