package com.hospital.service;

import com.hospital.dto.LoginRequest;
import com.hospital.dto.LoginResponse;
import com.hospital.dto.RegisterRequest;
import com.hospital.entity.*;
import com.hospital.repository.*;
import com.hospital.util.JwtUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final NurseRepository nurseRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    
    @Transactional
    public String register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }

        if (req.getRole() == null) {
            throw new RuntimeException("Role must be provided!");
        }

        // 🚫 Prevent creation of ADMIN from public register
        User.Role role = req.getRole();
        if (role == User.Role.ADMIN) {
            log.warn("Attempted admin registration via /auth/register for username {}. Forcing to PATIENT.", req.getUsername());
            role = User.Role.PATIENT;
        }

        // Create base User
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(role);
        user.setFullName(req.getFullName());
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);
        userRepository.save(user);

        // Create role-specific profile
        switch (role) {
            case DOCTOR -> {
                if (req.getFullName() == null || req.getFullName().isBlank()) {
                    throw new RuntimeException("Doctor full name is required!");
                }
                Doctor doctor = new Doctor();
                doctor.setUser(user);
                doctor.setFullName(req.getFullName());
                doctor.setSpecialization(req.getSpecialization());
                doctor.setContact(req.getContact());
                doctor.setAvailability(req.getAvailability());
                doctorRepository.save(doctor);
            }
            case NURSE -> {
                if (req.getFullName() == null || req.getFullName().isBlank()) {
                    throw new RuntimeException("Nurse full name is required!");
                }
                Nurse nurse = new Nurse();
                nurse.setUser(user);
                nurse.setFullName(req.getFullName());
                nurse.setDepartment(req.getDepartment());
                nurse.setShift(req.getShift());
                nurseRepository.save(nurse);
            }
            case PATIENT -> {
                if (req.getFullName() == null || req.getFullName().isBlank()) {
                    throw new RuntimeException("Patient full name is required!");
                }
                Patient patient = new Patient();
                patient.setUser(user);
                patient.setFullName(req.getFullName());
                patient.setAge(req.getAge() != null ? req.getAge() : 0);
                patient.setGender(req.getGender());
                patient.setAddress(req.getAddress());
                patient.setContact(req.getContact());
                patientRepository.save(patient);
            }
            case ADMIN -> {
                
                throw new RuntimeException("Admin cannot be registered via /auth/register");
            }
            default -> throw new RuntimeException("Unsupported role: " + role);
        }

        return "✅ User registered successfully as " + role;
    }

    /**
     * Register admin explicitly (only via /admin/create-admin with ROLE_ADMIN).
     */
    @Transactional
    public String registerAdmin(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }

        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(User.Role.ADMIN);
        user.setFullName(req.getFullName());
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);
        userRepository.save(user);

        return "✅ Admin registered successfully";
    }

    /**
     * Login user (JWT-based).
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest loginRequest) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(), loginRequest.getPassword()
                )
        );

        UserDetails principal = (UserDetails) auth.getPrincipal();
        User user = userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtil.generateToken(user);
        return new LoginResponse(token, user.getRole(), user.getUsername());
    }
}
