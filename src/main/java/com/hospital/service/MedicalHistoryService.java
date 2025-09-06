package com.hospital.service;

import com.hospital.dto.MedicalHistoryRequest;
import com.hospital.dto.MedicalHistoryResponse;
import com.hospital.entity.MedicalHistory;
import com.hospital.entity.User;
import com.hospital.repository.MedicalHistoryRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalHistoryService {

    private final MedicalHistoryRepository historyRepo;
    private final UserRepository userRepo;

    // 🔹 Add new medical history
    public MedicalHistoryResponse addHistory(MedicalHistoryRequest request) {
        User patient = userRepo.findByUsername(request.getPatientUsername())
                .orElseThrow(() -> new RuntimeException("Patient not found: " + request.getPatientUsername()));

        MedicalHistory history = MedicalHistory.builder()
                .illness(request.getIllness())
                .allergies(request.getAllergies())
                .medications(request.getMedications())
                .notes(request.getNotes())
                .user(patient)
                .build();

        return toResponse(historyRepo.save(history));
    }

    // 🔹 Get history for one patient
    public List<MedicalHistoryResponse> getPatientHistory(String username) {
        User patient = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        return historyRepo.findByUser(patient)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // 🔹 Get all history (Admin/Doctor/Nurse)
    public List<MedicalHistoryResponse> getAllHistory() {
        return historyRepo.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // 🔹 Delete history by ID
    public void deleteHistory(Long id) {
        historyRepo.deleteById(id);
    }

    // 🔹 Search by patient username
    public List<MedicalHistoryResponse> searchByUsername(String username) {
        return historyRepo.findByUserUsernameContainingIgnoreCase(username)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // 🔹 Search by illness
    public List<MedicalHistoryResponse> searchByIllness(String illness) {
        return historyRepo.findByIllnessContainingIgnoreCase(illness)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // 🔹 Search by date
    public List<MedicalHistoryResponse> searchByDate(LocalDateTime start, LocalDateTime end) {
        return historyRepo.findByCreatedAtBetween(start, end)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // 🔹 Mapper: Entity → DTO
    private MedicalHistoryResponse toResponse(MedicalHistory history) {
        return MedicalHistoryResponse.builder()
                .historyId(history.getHistoryId())
                .illness(history.getIllness())
                .allergies(history.getAllergies())
                .medications(history.getMedications())
                .notes(history.getNotes())
                .createdAt(history.getCreatedAt())
                .patientUsername(history.getUser().getUsername())
                .build();
    }
}
