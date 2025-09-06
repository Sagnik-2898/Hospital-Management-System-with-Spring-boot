package com.hospital.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "billing")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Billing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")                           // 🔧 CHANGE: map to PK column "id"
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false) // 🔧 CHANGE: FK column in your schema
    private Patient patient;

    @Column(name = "amount")
    private double amount;

    @Column(name = "description")				   // (present in your table)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;                         // values: PAID, UNPAID

    @Column(name = "created_at")                   // (present in your table)
    private LocalDateTime createdAt;

    @Column(name = "billing_date")                 // (present in your table)
    private LocalDate billingDate;

    @PrePersist
    public void prePersist() {
        if (status == null) status = Billing.Status.UNPAID;

        if (createdAt == null) createdAt = LocalDateTime.now();
        if (billingDate == null) billingDate = LocalDate.now();
    }

    public enum Status { PAID, UNPAID }
}
