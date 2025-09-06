-- ========================
-- USERS TABLE (already exists)
-- ========================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    enabled BOOLEAN NOT NULL,
    account_non_expired BOOLEAN NOT NULL,
    account_non_locked BOOLEAN NOT NULL,
    credentials_non_expired BOOLEAN NOT NULL
);

-- ========================
-- MEDICAL HISTORY (already exists)
-- ========================
CREATE TABLE IF NOT EXISTS medical_history (
    history_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    illness VARCHAR(255),
    allergies VARCHAR(255),
    medications VARCHAR(255),
    notes TEXT,
    created_at TIMESTAMP,
    user_id BIGINT,
    CONSTRAINT fk_medicalhistory_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ========================
-- PATIENTS
-- ========================
CREATE TABLE IF NOT EXISTS patients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255),
    age INT,
    gender VARCHAR(20),
    address VARCHAR(255),
    contact VARCHAR(50),
    user_id BIGINT UNIQUE,
    CONSTRAINT fk_patient_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ========================
-- DOCTORS
-- ========================
CREATE TABLE IF NOT EXISTS doctors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255),
    specialization VARCHAR(100),
    contact VARCHAR(50),
    availability VARCHAR(100),
    user_id BIGINT UNIQUE,
    CONSTRAINT fk_doctor_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ========================
-- NURSES
-- ========================
CREATE TABLE IF NOT EXISTS nurses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255),
    department VARCHAR(100),
    shift VARCHAR(50),
    user_id BIGINT UNIQUE,
    CONSTRAINT fk_nurse_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ========================
-- APPOINTMENTS
-- ========================
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_date DATETIME,
    status VARCHAR(20),
    patient_id BIGINT,
    doctor_id BIGINT,
    CONSTRAINT fk_appointment_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT fk_appointment_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id)
);

-- ========================
-- BILLING
-- ========================


