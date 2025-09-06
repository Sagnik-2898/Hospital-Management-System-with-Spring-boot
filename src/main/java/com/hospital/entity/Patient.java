package com.hospital.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private int age;
    private String gender;
    private String address;
    private String contact;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;   // linked to User table for login
}
