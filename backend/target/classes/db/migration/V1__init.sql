-- ============================================================================
-- Smart Studio Booking & Operations Management System (CHĒ STUDIO)
-- Flyway Migration: V1__init.sql
-- Target Engine: MySQL 8.0+ (InnoDB, utf8mb4)
-- Aligned with: docs/database-design.md
-- ============================================================================

-- 1. User & Access Management
CREATE TABLE accounts (
    account_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(120) NOT NULL,
    email         VARCHAR(160) NOT NULL UNIQUE,
    phone         VARCHAR(30),
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER','EDITOR','ACCOUNTANT','CLIENT') NOT NULL,
    is_active     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE clients (
    client_id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id        BIGINT NOT NULL UNIQUE,
    address           VARCHAR(255),
    preferred_contact VARCHAR(50),
    notes             TEXT,
    CONSTRAINT fk_clients_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE staff_profiles (
    staff_id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id          BIGINT NOT NULL UNIQUE,
    job_title           VARCHAR(100) NOT NULL,
    skill_area          VARCHAR(150),
    availability_status ENUM('AVAILABLE','BUSY','ON_LEAVE') NOT NULL DEFAULT 'AVAILABLE',
    CONSTRAINT fk_staff_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Service Types, Enquiries & Appointments
CREATE TABLE service_types (
    service_type_id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    title            VARCHAR(120) NOT NULL,
    description      TEXT,
    default_duration INT NOT NULL COMMENT 'Duration in minutes',
    active_flag      BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE enquiries (
    enquiry_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference_code  VARCHAR(30) NOT NULL UNIQUE,
    client_id       BIGINT NOT NULL,
    service_type_id BIGINT NOT NULL,
    event_date      DATE NOT NULL,
    venue           VARCHAR(255) NOT NULL,
    details         TEXT,
    source          VARCHAR(60),
    status          ENUM('NEW','IN_REVIEW','CONSULTATION','ACCEPTED','REJECTED','CLOSED') NOT NULL DEFAULT 'NEW',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_enquiries_client  FOREIGN KEY (client_id) REFERENCES clients(client_id),
    CONSTRAINT fk_enquiries_service FOREIGN KEY (service_type_id) REFERENCES service_types(service_type_id),
    INDEX idx_enquiries_client_status (client_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE appointments (
    appointment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    enquiry_id     BIGINT NOT NULL,
    staff_id       BIGINT,
    start_at       DATETIME NOT NULL,
    end_at         DATETIME NOT NULL,
    status         ENUM('REQUESTED','APPROVED','RESCHEDULE_SUGGESTED','REJECTED','COMPLETED') NOT NULL DEFAULT 'REQUESTED',
    CONSTRAINT fk_appointments_enquiry FOREIGN KEY (enquiry_id) REFERENCES enquiries(enquiry_id),
    CONSTRAINT fk_appointments_staff   FOREIGN KEY (staff_id) REFERENCES staff_profiles(staff_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Bookings & Production
CREATE TABLE bookings (
    booking_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    enquiry_id     BIGINT NOT NULL UNIQUE,
    reference_code VARCHAR(30) NOT NULL UNIQUE,
    confirmed_at   DATETIME,
    event_date     DATE NOT NULL,
    venue          VARCHAR(255) NOT NULL,
    agreed_amount  DECIMAL(12,2) NOT NULL,
    status         ENUM('CONFIRMED','PRODUCTION','EDITING','READY_FOR_REVIEW','COMPLETED','CANCELLED') NOT NULL DEFAULT 'CONFIRMED',
    CONSTRAINT fk_bookings_enquiry FOREIGN KEY (enquiry_id) REFERENCES enquiries(enquiry_id),
    INDEX idx_bookings_event_status (event_date, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE booking_crew (
    crew_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id  BIGINT NOT NULL,
    staff_id    BIGINT NOT NULL,
    crew_role   VARCHAR(80) NOT NULL,
    start_at    DATETIME NOT NULL,
    end_at      DATETIME NOT NULL,
    deadline_at DATETIME,
    CONSTRAINT fk_crew_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),
    CONSTRAINT fk_crew_staff   FOREIGN KEY (staff_id) REFERENCES staff_profiles(staff_id),
    INDEX idx_crew_staff_window (staff_id, start_at, end_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE job_tasks (
    task_id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id        BIGINT NOT NULL,
    assigned_staff_id BIGINT,
    task_name         VARCHAR(180) NOT NULL,
    phase             ENUM('PREPARATION','SHOOT','EDITING','DELIVERY') NOT NULL,
    due_at            DATETIME,
    priority          ENUM('LOW','MEDIUM','HIGH') NOT NULL DEFAULT 'MEDIUM',
    status            ENUM('TODO','IN_PROGRESS','DONE') NOT NULL DEFAULT 'TODO',
    CONSTRAINT fk_tasks_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),
    CONSTRAINT fk_tasks_staff   FOREIGN KEY (assigned_staff_id) REFERENCES staff_profiles(staff_id),
    INDEX idx_tasks_staff_due (assigned_staff_id, due_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Equipment Register & Allocations
CREATE TABLE equipment (
    equipment_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    asset_code       VARCHAR(40) NOT NULL UNIQUE,
    item_name        VARCHAR(140) NOT NULL,
    category         VARCHAR(60) NOT NULL COMMENT 'camera, lens, lighting, audio',
    condition_status ENUM('GOOD','NEEDS_REPAIR','DAMAGED','RETIRED') NOT NULL DEFAULT 'GOOD',
    purchase_date    DATE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE equipment_allocations (
    allocation_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    equipment_id        BIGINT NOT NULL,
    booking_id          BIGINT NOT NULL,
    issued_at           DATETIME NOT NULL,
    returned_at         DATETIME,
    condition_on_return VARCHAR(255),
    CONSTRAINT fk_alloc_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id),
    CONSTRAINT fk_alloc_booking   FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),
    INDEX idx_alloc_period (equipment_id, issued_at, returned_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Payments, Delivery & Feedback
CREATE TABLE payments (
    payment_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id     BIGINT NOT NULL,
    amount         DECIMAL(12,2) NOT NULL,
    payment_date   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    method         ENUM('CASH','BANK_TRANSFER','CARD','ONLINE') NOT NULL,
    reference_no   VARCHAR(80),
    payment_status ENUM('PENDING','PAID','FAILED','REFUNDED') NOT NULL DEFAULT 'PAID',
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),
    INDEX idx_payments_booking (booking_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE deliveries (
    delivery_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id        BIGINT NOT NULL,
    storage_url       VARCHAR(500) NOT NULL,
    access_expires_at DATETIME NOT NULL,
    uploaded_by       BIGINT NOT NULL,
    delivery_status   ENUM('UPLOADED','DELIVERED','EXPIRED','REVOKED') NOT NULL DEFAULT 'UPLOADED',
    CONSTRAINT fk_deliveries_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),
    CONSTRAINT fk_deliveries_staff   FOREIGN KEY (uploaded_by) REFERENCES staff_profiles(staff_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE reviews (
    review_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id   BIGINT NOT NULL UNIQUE,
    client_id    BIGINT NOT NULL,
    rating       TINYINT NOT NULL,
    comments     TEXT,
    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_reviews_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),
    CONSTRAINT fk_reviews_client  FOREIGN KEY (client_id) REFERENCES clients(client_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Notifications & Audit Trail
CREATE TABLE notifications (
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id      BIGINT NOT NULL,
    channel         ENUM('EMAIL','IN_APP') NOT NULL,
    message         VARCHAR(500) NOT NULL,
    sent_at         DATETIME,
    read_at         DATETIME,
    status          ENUM('QUEUED','SENT','FAILED') NOT NULL DEFAULT 'QUEUED',
    CONSTRAINT fk_notifications_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE audit_logs (
    audit_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id  BIGINT,
    entity_name VARCHAR(80) NOT NULL,
    entity_id   BIGINT NOT NULL,
    action      VARCHAR(60) NOT NULL,
    old_value   JSON,
    new_value   JSON,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
