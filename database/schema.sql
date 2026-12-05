CREATE DATABASE IF NOT EXISTS `health_monitoring` CHARACTER SET utf8mb4;
USE `health_monitoring`;

CREATE TABLE IF NOT EXISTS UserRegistration (
    user_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `name` TEXT NOT NULL,
    `email` TEXT NOT NULL,
    `password` TEXT NOT NULL,
    `phone` TEXT NOT NULL,
    `city` TEXT NOT NULL,
    `address` TEXT NOT NULL,
    `date_of_birth` TEXT NOT NULL,
    `gender` TEXT NOT NULL,
    `profile_photo` TEXT,
    `role` TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS UserLogin (
    login_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `user_id` INTEGER NOT NULL,
    `username` TEXT NOT NULL,
    `password` TEXT NOT NULL,
    `login_type` TEXT NOT NULL,
    FOREIGN KEY (`user_id`) REFERENCES UserRegistration(user_id)
);

CREATE TABLE IF NOT EXISTS PatientProfile (
    patient_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `user_id` INTEGER NOT NULL,
    `blood_group` TEXT NOT NULL,
    `height` REAL NOT NULL,
    `weight` REAL NOT NULL,
    `allergies` TEXT NOT NULL,
    `existing_conditions` TEXT NOT NULL,
    `emergency_contact_name` TEXT NOT NULL,
    `emergency_contact_phone` TEXT NOT NULL,
    FOREIGN KEY (`user_id`) REFERENCES UserRegistration(user_id)
);

CREATE TABLE IF NOT EXISTS Doctor (
    doctor_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `user_id` INTEGER NOT NULL,
    `specialization` TEXT NOT NULL,
    `qualification` TEXT NOT NULL,
    `hospital_name` TEXT NOT NULL,
    `experience_years` INTEGER NOT NULL,
    `license_number` TEXT NOT NULL,
    `consultation_fee` REAL NOT NULL,
    `availability_status` TEXT NOT NULL,
    `photo` TEXT,
    FOREIGN KEY (`user_id`) REFERENCES UserRegistration(user_id)
);

CREATE TABLE IF NOT EXISTS HealthDevice (
    device_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `patient_id` INTEGER NOT NULL,
    `device_name` TEXT NOT NULL,
    `device_type` TEXT NOT NULL,
    `manufacturer` TEXT NOT NULL,
    `serial_number` TEXT NOT NULL,
    `connection_status` TEXT NOT NULL,
    `last_synced` TEXT,
    `battery_level` INTEGER NOT NULL,
    FOREIGN KEY (`patient_id`) REFERENCES PatientProfile(patient_id)
);

CREATE TABLE IF NOT EXISTS VitalSigns (
    vitals_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `patient_id` INTEGER NOT NULL,
    `device_id` INTEGER NOT NULL,
    `heart_rate` INTEGER NOT NULL,
    `blood_pressure_systolic` INTEGER NOT NULL,
    `blood_pressure_diastolic` INTEGER NOT NULL,
    `body_temperature` REAL NOT NULL,
    `oxygen_level` INTEGER NOT NULL,
    `blood_sugar` REAL NOT NULL,
    `recorded_at` TEXT NOT NULL,
    FOREIGN KEY (`patient_id`) REFERENCES PatientProfile(patient_id),
    FOREIGN KEY (`device_id`) REFERENCES HealthDevice(device_id)
);

CREATE TABLE IF NOT EXISTS HealthAlert (
    alert_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `patient_id` INTEGER NOT NULL,
    `doctor_id` INTEGER NOT NULL,
    `alert_type` TEXT NOT NULL,
    `severity_level` TEXT NOT NULL,
    `message` TEXT NOT NULL,
    `is_resolved` INTEGER NOT NULL,
    `triggered_at` TEXT NOT NULL,
    `resolved_at` TEXT,
    FOREIGN KEY (`patient_id`) REFERENCES PatientProfile(patient_id),
    FOREIGN KEY (`doctor_id`) REFERENCES Doctor(doctor_id)
);

CREATE TABLE IF NOT EXISTS Appointment (
    appointment_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `patient_id` INTEGER NOT NULL,
    `doctor_id` INTEGER NOT NULL,
    `appointment_date` TEXT NOT NULL,
    `appointment_time` TEXT NOT NULL,
    `mode` TEXT NOT NULL,
    `status` TEXT NOT NULL,
    `notes` TEXT,
    FOREIGN KEY (`patient_id`) REFERENCES PatientProfile(patient_id),
    FOREIGN KEY (`doctor_id`) REFERENCES Doctor(doctor_id)
);

CREATE TABLE IF NOT EXISTS Prescription (
    prescription_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `appointment_id` INTEGER NOT NULL,
    `patient_id` INTEGER NOT NULL,
    `doctor_id` INTEGER NOT NULL,
    `diagnosis` TEXT NOT NULL,
    `medicines` TEXT NOT NULL,
    `dosage_instructions` TEXT NOT NULL,
    `prescribed_date` TEXT NOT NULL,
    `follow_up_date` TEXT,
    FOREIGN KEY (`appointment_id`) REFERENCES Appointment(appointment_id),
    FOREIGN KEY (`patient_id`) REFERENCES PatientProfile(patient_id),
    FOREIGN KEY (`doctor_id`) REFERENCES Doctor(doctor_id)
);

CREATE TABLE IF NOT EXISTS MedicalReport (
    report_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `patient_id` INTEGER NOT NULL,
    `doctor_id` INTEGER NOT NULL,
    `report_type` TEXT NOT NULL,
    `description` TEXT NOT NULL,
    `report_file` TEXT,
    `report_date` TEXT NOT NULL,
    FOREIGN KEY (`patient_id`) REFERENCES PatientProfile(patient_id),
    FOREIGN KEY (`doctor_id`) REFERENCES Doctor(doctor_id)
);

CREATE TABLE IF NOT EXISTS Payment (
    payment_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `user_id` INTEGER NOT NULL,
    `amount` REAL NOT NULL,
    `payment_method` TEXT NOT NULL,
    `transaction_id` TEXT NOT NULL,
    `status` TEXT NOT NULL,
    `related_appointment` INTEGER NOT NULL,
    `payment_date` TEXT NOT NULL,
    FOREIGN KEY (`user_id`) REFERENCES UserRegistration(user_id),
    FOREIGN KEY (`related_appointment`) REFERENCES Appointment(appointment_id)
);

CREATE TABLE IF NOT EXISTS MedicationReminder (
    reminder_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `patient_id` INTEGER NOT NULL,
    `prescription_id` INTEGER NOT NULL,
    `medicine_name` TEXT NOT NULL,
    `dosage` TEXT NOT NULL,
    `reminder_time` TEXT NOT NULL,
    `frequency` TEXT NOT NULL,
    `is_active` INTEGER NOT NULL,
    `start_date` TEXT NOT NULL,
    `end_date` TEXT,
    FOREIGN KEY (`patient_id`) REFERENCES PatientProfile(patient_id),
    FOREIGN KEY (`prescription_id`) REFERENCES Prescription(prescription_id)
);

CREATE TABLE IF NOT EXISTS HealthHistory (
    history_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `patient_id` INTEGER NOT NULL,
    `condition` TEXT NOT NULL,
    `diagnosed_date` TEXT NOT NULL,
    `treatment_given` TEXT NOT NULL,
    `treating_doctor` INTEGER NOT NULL,
    `recovery_status` TEXT NOT NULL,
    `notes` TEXT,
    FOREIGN KEY (`patient_id`) REFERENCES PatientProfile(patient_id),
    FOREIGN KEY (`treating_doctor`) REFERENCES Doctor(doctor_id)
);

CREATE TABLE IF NOT EXISTS Notification (
    notification_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `user_id` INTEGER NOT NULL,
    `title` TEXT NOT NULL,
    `message` TEXT NOT NULL,
    `notification_type` TEXT NOT NULL,
    `is_read` INTEGER NOT NULL,
    `created_at` TEXT NOT NULL,
    FOREIGN KEY (`user_id`) REFERENCES UserRegistration(user_id)
);

CREATE TABLE IF NOT EXISTS Feedback (
    feedback_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    `patient_id` INTEGER NOT NULL,
    `doctor_id` INTEGER NOT NULL,
    `rating` INTEGER NOT NULL,
    `comments` TEXT,
    `feedback_date` TEXT NOT NULL,
    FOREIGN KEY (`patient_id`) REFERENCES PatientProfile(patient_id),
    FOREIGN KEY (`doctor_id`) REFERENCES Doctor(doctor_id)
);
