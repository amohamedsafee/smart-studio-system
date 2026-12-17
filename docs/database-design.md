# Smart Studio System: Database Design

## 1. Overview
The database uses **MySQL 8** as its primary relational (SQL) data store, accessed through Spring Data JPA with schema versioned by Flyway migrations (`backend/src/main/resources/db/migration`). The schema is built around client relationships and production operations, enforcing integrity through foreign keys, enums and transactional checks.

## 2. Entity Relationship Diagram (ERD)

```mermaid
erDiagram
    ACCOUNTS ||--o| CLIENTS : "has profile"
    ACCOUNTS ||--o| STAFF_PROFILES : "has profile"
    ACCOUNTS ||--o{ NOTIFICATIONS : receives
    ACCOUNTS ||--o{ AUDIT_LOGS : performs

    CLIENTS ||--o{ ENQUIRIES : submits
    CLIENTS ||--o{ REVIEWS : writes
    SERVICE_TYPES ||--o{ ENQUIRIES : "requested as"

    ENQUIRIES ||--o{ APPOINTMENTS : "has consultations"
    ENQUIRIES ||--o| BOOKINGS : "converts to"
    STAFF_PROFILES ||--o{ APPOINTMENTS : attends

    BOOKINGS ||--o{ JOB_TASKS : has
    BOOKINGS ||--o{ BOOKING_CREW : "staffed by"
    BOOKINGS ||--o{ EQUIPMENT_ALLOCATIONS : uses
    BOOKINGS ||--o{ PAYMENTS : has
    BOOKINGS ||--o{ DELIVERIES : "delivered via"
    BOOKINGS ||--o| REVIEWS : receives

    STAFF_PROFILES ||--o{ JOB_TASKS : "assigned to"
    STAFF_PROFILES ||--o{ BOOKING_CREW : works
    STAFF_PROFILES ||--o{ DELIVERIES : uploads
    EQUIPMENT ||--o{ EQUIPMENT_ALLOCATIONS : "allocated in"

    ACCOUNTS {
        bigint account_id PK
        varchar full_name
        varchar email UK
        varchar phone
        varchar password_hash
        enum role "ADMIN, RECEPTIONIST, PHOTOGRAPHER, VIDEOGRAPHER, EDITOR, ACCOUNTANT, CLIENT"
        boolean is_active
        datetime created_at
        datetime updated_at
    }
    CLIENTS {
        bigint client_id PK
        bigint account_id FK
        varchar address
        varchar preferred_contact
        text notes
    }
    SERVICE_TYPES {
        bigint service_type_id PK
        varchar title
        text description
        int default_duration "minutes"
        boolean active_flag
    }
    ENQUIRIES {
        bigint enquiry_id PK
        varchar reference_code UK
        bigint client_id FK
        bigint service_type_id FK
        date event_date
        varchar venue
        text details
        varchar source
        enum status "NEW, IN_REVIEW, CONSULTATION, ACCEPTED, REJECTED, CLOSED"
        datetime created_at
    }
    APPOINTMENTS {
        bigint appointment_id PK
        bigint enquiry_id FK
        bigint staff_id FK
        datetime start_at
        datetime end_at
        enum status "REQUESTED, APPROVED, RESCHEDULE_SUGGESTED, REJECTED, COMPLETED"
    }
    BOOKINGS {
        bigint booking_id PK
        bigint enquiry_id FK
        varchar reference_code UK
        datetime confirmed_at
        date event_date
        varchar venue
        decimal agreed_amount
        enum status "CONFIRMED, PRODUCTION, EDITING, READY_FOR_REVIEW, COMPLETED, CANCELLED"
    }
    STAFF_PROFILES {
        bigint staff_id PK
        bigint account_id FK
        varchar job_title
        varchar skill_area
        enum availability_status "AVAILABLE, BUSY, ON_LEAVE"
    }
    BOOKING_CREW {
        bigint crew_id PK
        bigint booking_id FK
        bigint staff_id FK
        varchar crew_role
        datetime start_at
        datetime end_at
        datetime deadline_at
    }
    JOB_TASKS {
        bigint task_id PK
        bigint booking_id FK
        bigint assigned_staff_id FK
        varchar task_name
        enum phase "PREPARATION, SHOOT, EDITING, DELIVERY"
        datetime due_at
        enum priority "LOW, MEDIUM, HIGH"
        enum status "TODO, IN_PROGRESS, DONE"
    }
    EQUIPMENT {
        bigint equipment_id PK
        varchar asset_code UK
        varchar item_name
        varchar category "camera, lens, lighting, audio"
        enum condition_status "GOOD, NEEDS_REPAIR, DAMAGED, RETIRED"
        date purchase_date
    }
    EQUIPMENT_ALLOCATIONS {
        bigint allocation_id PK
        bigint equipment_id FK
        bigint booking_id FK
        datetime issued_at
        datetime returned_at
        varchar condition_on_return
    }
    PAYMENTS {
        bigint payment_id PK
        bigint booking_id FK
        decimal amount
        datetime payment_date
        enum method "CASH, BANK_TRANSFER, CARD, ONLINE"
        varchar reference_no
        enum payment_status "PENDING, PAID, FAILED, REFUNDED"
    }
    DELIVERIES {
        bigint delivery_id PK
        bigint booking_id FK
        varchar storage_url
        datetime access_expires_at
        bigint uploaded_by FK
        enum delivery_status "UPLOADED, DELIVERED, EXPIRED, REVOKED"
    }
    REVIEWS {
        bigint review_id PK
        bigint booking_id FK
        bigint client_id FK
        tinyint rating
        text comments
        datetime submitted_at
    }
    NOTIFICATIONS {
        bigint notification_id PK
        bigint account_id FK
        enum channel "EMAIL, IN_APP"
        varchar message
        datetime sent_at
        datetime read_at
        enum status "QUEUED, SENT, FAILED"
    }
    AUDIT_LOGS {
        bigint audit_id PK
        bigint account_id FK
        varchar entity_name
        bigint entity_id
        varchar action
        json old_value
        json new_value
        datetime created_at
    }
```

## 3. Core Tables and Attributes

### 3.1. User & Access Management
*  **`accounts`**: Login identity and role. *Columns*: `account_id`, `full_name`, `email`, `phone`, `password_hash`, `role`, `is_active`.
*  **`clients`**: Client-specific profile. *Columns*: `client_id`, `account_id`, `address`, `preferred_contact`, `notes`.
*  **`staff_profiles`**: Staff details and skills. *Columns*: `staff_id`, `account_id`, `job_title`, `skill_area`, `availability_status`.

### 3.2. Enquiries & Appointments
*  **`service_types`**: Available studio services (wedding, portrait, corporate, etc.). *Columns*: `service_type_id`, `title`, `description`, `default_duration`, `active_flag`.
*  **`enquiries`**: Incoming client requests. *Columns*: `enquiry_id`, `reference_code`, `client_id`, `service_type_id`, `event_date`, `venue`, `details`, `source`, `status`.
*  **`appointments`**: Consultations and studio visits. *Columns*: `appointment_id`, `enquiry_id`, `staff_id`, `start_at`, `end_at`, `status`.

### 3.3. Bookings & Production
*  **`bookings`**: Accepted jobs. *Columns*: `booking_id`, `enquiry_id`, `reference_code`, `confirmed_at`, `event_date`, `venue`, `agreed_amount`, `status`.
*  **`booking_crew`** *(supporting table added to satisfy FR-07 and the crew-overlap rule)*: Crew assignment with role, work window and deadline.
*  **`job_tasks`**: Production task tracking. *Columns*: `task_id`, `booking_id`, `assigned_staff_id`, `task_name`, `due_at`, `priority`, `status`.

### 3.4. Equipment
*  **`equipment`**: Studio asset register. *Columns*: `equipment_id`, `asset_code`, `item_name`, `category`, `condition_status`, `purchase_date`.
*  **`equipment_allocations`**: Issue and return history. *Columns*: `allocation_id`, `equipment_id`, `booking_id`, `issued_at`, `returned_at`, `condition_on_return`.

### 3.5. Payments, Delivery & Feedback
*  **`payments`**: Deposit and balance records. *Columns*: `payment_id`, `booking_id`, `amount`, `payment_date`, `method`, `reference_no`, `payment_status`.
*  **`deliveries`**: Final media handover. *Columns*: `delivery_id`, `booking_id`, `storage_url`, `access_expires_at`, `uploaded_by`, `delivery_status`.
*  **`reviews`**: Client feedback. *Columns*: `review_id`, `booking_id`, `client_id`, `rating`, `comments`, `submitted_at`.

### 3.6. Notifications & Audit
*  **`notifications`**: Email and in-app history. *Columns*: `notification_id`, `account_id`, `channel`, `message`, `sent_at`, `read_at`, `status`.
*  **`audit_logs`** *(supporting table for the audit-trail requirement)*: Who changed what on bookings, payments, equipment and permissions.

## 4. Sample DDL (MySQL 8)

```sql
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
) ENGINE=InnoDB;

CREATE TABLE bookings (
  booking_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
  enquiry_id     BIGINT NOT NULL UNIQUE,
  reference_code VARCHAR(30) NOT NULL UNIQUE,
  confirmed_at   DATETIME,
  event_date     DATE NOT NULL,
  venue          VARCHAR(255) NOT NULL,
  agreed_amount  DECIMAL(12,2) NOT NULL,
  status         ENUM('CONFIRMED','PRODUCTION','EDITING','READY_FOR_REVIEW','COMPLETED','CANCELLED') NOT NULL DEFAULT 'CONFIRMED',
  FOREIGN KEY (enquiry_id) REFERENCES enquiries(enquiry_id)
) ENGINE=InnoDB;

CREATE TABLE equipment_allocations (
  allocation_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
  equipment_id        BIGINT NOT NULL,
  booking_id          BIGINT NOT NULL,
  issued_at           DATETIME NOT NULL,
  returned_at         DATETIME,
  condition_on_return VARCHAR(255),
  FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id),
  FOREIGN KEY (booking_id)   REFERENCES bookings(booking_id),
  INDEX idx_alloc_period (equipment_id, issued_at, returned_at)
) ENGINE=InnoDB;

-- Outstanding balance for a booking
SELECT b.agreed_amount - COALESCE(SUM(p.amount), 0) AS outstanding
FROM bookings b
LEFT JOIN payments p ON p.booking_id = b.booking_id AND p.payment_status = 'PAID'
WHERE b.booking_id = ?
GROUP BY b.booking_id;
```

## 5. Key Constraints & Data Integrity

1.  **Equipment Overlap Prevention**: Before saving an allocation, the service runs (inside a transaction, locking the equipment row with `SELECT ... FOR UPDATE`) a check that no allocation for the same `equipment_id` overlaps `[issued_at, returned_at]`. Overlap condition: `existing.start < new.end AND existing.end > new.start`.
2.  **Staff Overlap Prevention**: Same pattern applied to `booking_crew` windows per `staff_id`.
3.  **Referential Integrity**: Strict foreign keys (e.g. a booking cannot exist without a valid enquiry; a task needs a valid booking).
4.  **Booking Lifecycle Validation**: Status changes validated in the service layer against an allowed-transition map; each change written to `audit_logs`.
5.  **Balance Derivation**: Outstanding balance is always computed (`agreed_amount − SUM(PAID payments)`), never stored, so it cannot drift.
6.  **Review Eligibility**: A review may be inserted only if `bookings.status = 'COMPLETED'` and the booking's enquiry belongs to the submitting client; `UNIQUE(booking_id)` allows one review per booking.
7.  **Media Access**: `deliveries.access_expires_at` is checked on every download request; expired links return `403`.
8.  **Indexes**: `enquiries(client_id, status)`, `bookings(event_date, status)`, `job_tasks(assigned_staff_id, due_at)`, `payments(booking_id)`.
