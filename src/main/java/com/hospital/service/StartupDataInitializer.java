package com.hospital.service;

import com.hospital.entity.*;
import com.hospital.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartupDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final NurseRepository nurseRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // ✅ Create sample Doctor
        if (userRepository.findByUsername("doctor1").isEmpty()) {
            User doctorUser = new User();
            doctorUser.setUsername("doctor1");
            doctorUser.setPassword(passwordEncoder.encode("password123"));
            doctorUser.setRole(User.Role.DOCTOR); // 🔥 FIXED
            doctorUser.setEnabled(true);
            doctorUser.setAccountNonExpired(true);
            doctorUser.setAccountNonLocked(true);
            doctorUser.setCredentialsNonExpired(true);
            userRepository.save(doctorUser);

            Doctor doctor = new Doctor();
            doctor.setFullName("Dr. John Smith");
            doctor.setSpecialization("Cardiology");
            doctor.setContact("9876543210");
            doctor.setAvailability("Mon-Fri 10am-5pm");
            doctor.setUser(doctorUser);
            doctorRepository.save(doctor);
        }

        // ✅ Create sample Nurse
        if (userRepository.findByUsername("nurse1").isEmpty()) {
            User nurseUser = new User();
            nurseUser.setUsername("nurse1");
            nurseUser.setPassword(passwordEncoder.encode("password123"));
            nurseUser.setRole(User.Role.NURSE); // 🔥 FIXED
            nurseUser.setEnabled(true);
            nurseUser.setAccountNonExpired(true);
            nurseUser.setAccountNonLocked(true);
            nurseUser.setCredentialsNonExpired(true);
            userRepository.save(nurseUser);

            Nurse nurse = new Nurse();
            nurse.setFullName("Nurse Mary Johnson");
            nurse.setDepartment("Emergency");
            nurse.setShift("Night");
            nurse.setUser(nurseUser);
            nurseRepository.save(nurse);
        }

        // ✅ Create sample Patient
        if (userRepository.findByUsername("patient1").isEmpty()) {
            User patientUser = new User();
            patientUser.setUsername("patient1");
            patientUser.setPassword(passwordEncoder.encode("password123"));
            patientUser.setRole(User.Role.PATIENT); // 🔥 FIXED
            patientUser.setEnabled(true);
            patientUser.setAccountNonExpired(true);
            patientUser.setAccountNonLocked(true);
            patientUser.setCredentialsNonExpired(true);
            userRepository.save(patientUser);

            Patient patient = new Patient();
            patient.setFullName("Alice Brown");
            patient.setAge(28);
            patient.setGender("Female");
            patient.setAddress("123 Main Street");
            patient.setContact("9123456780");
            patient.setUser(patientUser);
            patientRepository.save(patient);
        }
    }
}
