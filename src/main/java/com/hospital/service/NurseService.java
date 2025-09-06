package com.hospital.service;

import com.hospital.entity.Nurse;
import com.hospital.entity.User;
import com.hospital.repository.NurseRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NurseService {

    private final NurseRepository nurseRepository;
    private final UserRepository userRepository;

    public Nurse save(Nurse nurse) {
        return nurseRepository.save(nurse);
    }

    public List<Nurse> getAll() {
        return nurseRepository.findAll();
    }

    public Optional<Nurse> getById(Long id) {
        return nurseRepository.findById(id);
    }

    public Optional<Nurse> getByUsername(String username) {
        return nurseRepository.findByUserUsername(username);
    }

    /**
     * Return the nurse profile by username; if missing, auto-create it
     * for the user with ROLE_NURSE.
     */
    public Nurse getOrCreateByUsername(String username) {
        // find the underlying user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + username));

        if (user.getRole() != User.Role.NURSE) {
            throw new IllegalStateException("User is not a NURSE: " + username);
        }

        return nurseRepository.findByUserUsername(username).orElseGet(() -> {
            Nurse n = new Nurse();
            // seed with whatever you have on User (fullName commonly present)
            n.setFullName(user.getFullName());
            n.setDepartment(null);
            n.setShift(null);
            n.setUser(user);
            return nurseRepository.save(n);
        });
    }

    public void delete(Long id) {
        nurseRepository.deleteById(id);
    }
}
