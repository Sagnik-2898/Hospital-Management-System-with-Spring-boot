package com.hospital.repository;

import com.hospital.entity.MedicalHistory;
import com.hospital.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface MedicalHistoryRepository extends JpaRepository<MedicalHistory, Long> {
    List<MedicalHistory> findByUser(User user);
    List<MedicalHistory> findByUserUsernameContainingIgnoreCase(String username);

    List<MedicalHistory> findByIllnessContainingIgnoreCase(String illness);

    List<MedicalHistory> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    @Modifying
    @Query("delete from MedicalHistory m where m.user.id = :userId")
    void deleteByUserId(Long userId);
}
