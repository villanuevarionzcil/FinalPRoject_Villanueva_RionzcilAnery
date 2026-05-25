-- ============================================================
-- Dormitory Management System - Database Script
-- Database: dormitory_db
-- Author: OOP Final Project
-- ============================================================

DROP DATABASE IF EXISTS dormitory_db;
CREATE DATABASE dormitory_db;
USE dormitory_db;

-- ============================================================
-- TABLE 1: room_types (Master)
-- ============================================================
CREATE TABLE room_types ( 
    room_type_id   INT AUTO_INCREMENT PRIMARY KEY,
    type_name      VARCHAR(50)    NOT NULL UNIQUE,
    monthly_rate   DECIMAL(10,2)  NOT NULL,
    max_occupants  INT            NOT NULL DEFAULT 1,
    description    VARCHAR(255)
);

-- ============================================================
-- TABLE 2: rooms (Master, FK -> room_types)
-- ============================================================
CREATE TABLE rooms (
    room_id        INT AUTO_INCREMENT PRIMARY KEY,
    room_number    VARCHAR(20)    NOT NULL UNIQUE,
    floor          INT            NOT NULL,
    room_type_id   INT            NOT NULL,
    status         ENUM('Available','Occupied','Under Maintenance') NOT NULL DEFAULT 'Available',
    notes          VARCHAR(255),
    CONSTRAINT fk_room_type FOREIGN KEY (room_type_id) REFERENCES room_types(room_type_id)
);

-- ============================================================
-- TABLE 3: students (Master)
-- ============================================================
CREATE TABLE students (
    student_id      INT AUTO_INCREMENT PRIMARY KEY,
    student_code    VARCHAR(20)   NOT NULL UNIQUE,
    first_name      VARCHAR(80)   NOT NULL,
    last_name       VARCHAR(80)   NOT NULL,
    email           VARCHAR(100)  NOT NULL UNIQUE,
    phone           VARCHAR(20),
    address         VARCHAR(255),
    gender          ENUM('Male','Female','Other') NOT NULL,
    enrollment_date DATE          NOT NULL
);

-- ============================================================
-- TABLE 4: tenants (Transaction Header, FK -> students, rooms)
-- ============================================================
CREATE TABLE tenants (
    tenant_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_id  INT  NOT NULL,
    room_id     INT  NOT NULL,
    start_date  DATE NOT NULL,
    end_date    DATE,
    status      ENUM('Active','Ended','Evicted') NOT NULL DEFAULT 'Active',
    CONSTRAINT fk_tenant_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_tenant_room    FOREIGN KEY (room_id)    REFERENCES rooms(room_id)
);

-- ============================================================
-- TABLE 5: payments (Transaction Detail, FK -> tenants)
-- ============================================================
CREATE TABLE payments (
    payment_id      INT AUTO_INCREMENT PRIMARY KEY,
    tenant_id       INT            NOT NULL,
    amount          DECIMAL(10,2)  NOT NULL,
    payment_date    DATE           NOT NULL,
    payment_method  ENUM('Cash','Bank Transfer','GCash','Maya') NOT NULL DEFAULT 'Cash',
    remarks         VARCHAR(255),
    CONSTRAINT fk_payment_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(tenant_id) ON DELETE CASCADE
);

-- ============================================================
-- SAMPLE DATA
-- ============================================================

INSERT INTO room_types (type_name, monthly_rate, max_occupants, description) VALUES
('Single Room',   3500.00, 1, 'Private room for one occupant with basic amenities'),
('Double Room',   2800.00, 2, 'Shared room for two occupants'),
('Suite',         5500.00, 1, 'Premium private room with ensuite bathroom'),
('Quad Room',     2000.00, 4, 'Shared room for up to four occupants'),
('Studio Unit',   6500.00, 1, 'Self-contained studio with kitchenette');

INSERT INTO rooms (room_number, floor, room_type_id, status, notes) VALUES
('101', 1, 1, 'Available',          'Near entrance'),
('102', 1, 2, 'Occupied',           NULL),
('103', 1, 2, 'Available',          NULL),
('104', 1, 4, 'Available',          'Fits 4 beds'),
('201', 2, 3, 'Occupied',           'Corner suite'),
('202', 2, 1, 'Under Maintenance',  'AC being repaired'),
('203', 2, 5, 'Available',          'Studio with city view'),
('204', 2, 4, 'Occupied',           NULL),
('301', 3, 3, 'Available',          'Top floor suite'),
('302', 3, 1, 'Available',          NULL);

INSERT INTO students (student_code, first_name, last_name, email, phone, address, gender, enrollment_date) VALUES
('2024-0001', 'Maria',    'Santos',   'maria.santos@school.edu',   '09171234567', '123 Rizal St, Manila',       'Female', '2024-06-10'),
('2024-0002', 'Juan',     'Dela Cruz','juan.delacruz@school.edu',  '09181234567', '456 Bonifacio Ave, Quezon',  'Male',   '2024-06-10'),
('2024-0003', 'Ana',      'Reyes',    'ana.reyes@school.edu',      '09191234567', '789 Mabini Blvd, Pasig',     'Female', '2024-06-12'),
('2024-0004', 'Pedro',    'Bautista', 'pedro.bautista@school.edu', '09201234567', '321 Luna St, Makati',        'Male',   '2024-06-15'),
('2024-0005', 'Clara',    'Gomez',    'clara.gomez@school.edu',    '09211234567', '654 Burgos Rd, Taguig',      'Female', '2024-06-18'),
('2024-0006', 'Ramon',    'Torres',   'ramon.torres@school.edu',   '09221234567', '987 Quezon Ave, Caloocan',   'Male',   '2024-07-01'),
('2024-0007', 'Liza',     'Flores',   'liza.flores@school.edu',    '09231234567', '147 Magsaysay St, Pasay',    'Female', '2024-07-05'),
('2024-0008', 'Andres',   'Ramos',    'andres.ramos@school.edu',   '09241234567', '258 Lawton Ave, Manila',     'Male',   '2024-07-10');

INSERT INTO tenants (student_id, room_id, start_date, end_date, status) VALUES
(1, 2,  '2024-07-01', NULL,         'Active'),
(2, 5,  '2024-07-01', NULL,         'Active'),
(3, 8,  '2024-07-15', NULL,         'Active'),
(4, 2,  '2024-07-15', NULL,         'Active'),
(5, 8,  '2024-08-01', '2025-01-31', 'Ended'),
(6, 8,  '2024-08-01', NULL,         'Active'),
(7, 8,  '2025-01-10', NULL,         'Active');

INSERT INTO payments (tenant_id, amount, payment_date, payment_method, remarks) VALUES
(1, 2800.00, '2024-07-01', 'Cash',          'First month payment'),
(1, 2800.00, '2024-08-01', 'GCash',         'August payment'),
(1, 2800.00, '2024-09-01', 'GCash',         'September payment'),
(2, 5500.00, '2024-07-01', 'Bank Transfer', 'First month - suite'),
(2, 5500.00, '2024-08-02', 'Bank Transfer', 'August payment'),
(3, 2000.00, '2024-07-15', 'Cash',          'First month payment'),
(4, 2800.00, '2024-07-15', 'Cash',          'First month payment'),
(4, 2800.00, '2024-08-15', 'Maya',          'August payment'),
(5, 2000.00, '2024-08-01', 'Cash',          'First month payment'),
(6, 2000.00, '2024-08-01', 'GCash',         'First month payment'),
(7, 2000.00, '2025-01-10', 'Cash',          'First month payment');
