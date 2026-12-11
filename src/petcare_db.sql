-- ========================================================
-- PETCARE DATABASE SETUP SCRIPT
-- Database: petcare_db
-- Compatibility: MySQL 8.0+ / MariaDB 10+
-- ========================================================

CREATE DATABASE IF NOT EXISTS `petcare_db`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `petcare_db`;

-- 1. USERS TABLE
DROP TABLE IF EXISTS `appointments`;
DROP TABLE IF EXISTS `health_records`;
DROP TABLE IF EXISTS `pets`;
DROP TABLE IF EXISTS `services`;
DROP TABLE IF EXISTS `users`;

CREATE TABLE `users` (
    `user_id` INT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `email` VARCHAR(120) NOT NULL UNIQUE,
    `password_hash` VARCHAR(255) NOT NULL,
    `role` VARCHAR(20) DEFAULT 'user',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. PETS TABLE
CREATE TABLE `pets` (
    `pet_id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL,
    `name` VARCHAR(80) NOT NULL,
    `species` VARCHAR(40) NOT NULL,
    `breed` VARCHAR(80),
    `age` VARCHAR(30),
    `gender` ENUM('Male', 'Female', 'Unknown') DEFAULT 'Unknown',
    `weight_kg` DECIMAL(5,2),
    `microchip_no` VARCHAR(50),
    `special_notes` TEXT,
    `status` VARCHAR(30) DEFAULT 'Healthy',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. SERVICES TABLE
CREATE TABLE `services` (
    `service_id` INT AUTO_INCREMENT PRIMARY KEY,
    `service_name` VARCHAR(100) NOT NULL,
    `category` VARCHAR(50) NOT NULL,
    `price` DECIMAL(7,2) NOT NULL,
    `description` TEXT,
    `duration_mins` INT DEFAULT 30
) ENGINE=InnoDB;

-- 4. APPOINTMENTS TABLE
CREATE TABLE `appointments` (
    `appointment_id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL,
    `pet_id` INT NOT NULL,
    `service_name` VARCHAR(100) NOT NULL,
    `doctor_name` VARCHAR(100),
    `appointment_date` DATE NOT NULL,
    `time_slot` VARCHAR(30) NOT NULL,
    `status` ENUM('Pending', 'Confirmed', 'Completed', 'Cancelled') DEFAULT 'Confirmed',
    `notes` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`) ON DELETE CASCADE,
    FOREIGN KEY (`pet_id`) REFERENCES `pets`(`pet_id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. HEALTH & VACCINATION RECORDS
CREATE TABLE `health_records` (
    `record_id` INT AUTO_INCREMENT PRIMARY KEY,
    `pet_id` INT NOT NULL,
    `treatment_name` VARCHAR(100) NOT NULL,
    `category` VARCHAR(50) NOT NULL,
    `administered_date` DATE NOT NULL,
    `next_due_date` DATE,
    `batch_number` VARCHAR(50),
    `vet_notes` TEXT,
    `status` VARCHAR(30) DEFAULT 'Up to date',
    FOREIGN KEY (`pet_id`) REFERENCES `pets`(`pet_id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ========================================================
-- SEED INITIAL DATA
-- ========================================================

-- Insert Sample Users
-- Note: Passwords below also support direct verification in LoginServlet
INSERT INTO `users` (`user_id`, `name`, `username`, `email`, `password_hash`, `role`) VALUES
(1, 'Ananya Sharma', 'ananya123', 'ananya@gmail.com', 'Ananya@123', 'user'),
(2, 'Rahul Verma', 'rahul123', 'rahul@gmail.com', 'Rahul@123', 'user'),
(3, 'PetCare Admin', 'admin', 'admin@petcare.com', 'admin123', 'admin');

-- Insert Sample Pets
INSERT INTO `pets` (`pet_id`, `user_id`, `name`, `species`, `breed`, `age`, `gender`, `weight_kg`, `microchip_no`, `special_notes`, `status`) VALUES
(1, 1, 'Bruno', 'Dog', 'Golden Retriever', '2.5 Years', 'Male', 28.00, '9851410029381', 'Loves fetch. Friendly with kids. Mild chicken allergy.', 'Healthy'),
(2, 1, 'Milo', 'Cat', 'Persian Cat', '1.2 Years', 'Female', 4.20, '9851410029382', 'Indoor cat. Hypoallergenic diet only.', 'Healthy');

-- Insert Services
INSERT INTO `services` (`service_id`, `service_name`, `category`, `price`, `description`, `duration_mins`) VALUES
(1, 'Veterinary Wellness Exam', 'Clinical', 35.00, 'Complete head-to-tail physical inspection', 30),
(2, 'Luxury Grooming & Spa', 'Grooming', 45.00, 'Warm bath, haircut, nail trim, ear cleaning', 60),
(3, 'Vaccination & Boosters', 'Preventive', 30.00, 'Core rabies and DHPP/FVRCP boosters', 20),
(4, 'Daycare & Boarding', 'Boarding', 55.00, 'Luxury climate-controlled overnight suites', 1440),
(5, 'Dental Cleaning & Polish', 'Dental', 50.00, 'Ultrasonic scaling and tartar removal', 45);

-- Insert Sample Appointments
INSERT INTO `appointments` (`appointment_id`, `user_id`, `pet_id`, `service_name`, `doctor_name`, `appointment_date`, `time_slot`, `status`, `notes`) VALUES
(1, 1, 1, 'Rabies Booster & Checkup', 'Dr. Sarah Jenkins (DVM)', '2026-11-05', '10:30 AM', 'Confirmed', 'Annual booster reminder'),
(2, 1, 2, 'Luxury Grooming & Spa', 'Alex Rivera (Lead Groomer)', '2026-11-12', '02:00 PM', 'Confirmed', 'Nail clipping & bath');

-- Insert Health Records
INSERT INTO `health_records` (`record_id`, `pet_id`, `treatment_name`, `category`, `administered_date`, `next_due_date`, `batch_number`, `vet_notes`, `status`) VALUES
(1, 1, 'Rabies 3-Year Vaccine', 'Vaccine', '2023-11-10', '2026-11-05', 'RAB-8890', 'Booster due soon', 'Due Soon'),
(2, 1, 'DHPP Booster', 'Vaccine', '2026-03-15', '2027-03-15', 'DHPP-9901', 'Healthy response', 'Up to date'),
(3, 2, 'FVRCP Feline Vaccine', 'Vaccine', '2026-04-20', '2027-04-20', 'FVR-3329', 'No adverse reaction', 'Up to date');

