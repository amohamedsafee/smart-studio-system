# Smart Studio System: Architecture Design

## 1. Architectural Overview
The Smart Studio Booking & Operations Management System is a **3-tier application delivered as a Modular Monolith**. One Spring Boot application hosts clearly separated domain modules (enquiries, bookings, production, equipment, payments, delivery). This keeps deployment simple while preserving boundaries that allow a module (e.g. notifications or media delivery) to be extracted later.

## 2. Technology Stack
*   **Frontend**: Vue 3 + TypeScript (Vite), Pinia, Vue Router
*   **UI Styling**: Tailwind CSS
*   **Backend**: Java Spring Boot (Spring Web, Spring Data JPA, Spring Validation)
*   **Database**: MySQL 8 (relational, managed through Flyway migrations)
*   **API Communication**: REST API (JSON)
*   **Authentication**: Spring Security + JWT (role-based)
*   **Media Storage**: Amazon S3 or Cloudinary (files stored outside the database; only URLs/keys in MySQL)
*   **Notifications**: SMTP email + in-app alerts
*   **Testing**: JUnit, Mockito, Playwright
*   **Deployment**: Docker + AWS or Render

## 3. High-Level Component Diagram

```mermaid
flowchart TB
    subgraph CLIENT["Presentation Layer (Vue 3)"]
        Portal["Client Portal"]
        Staff["Staff Workspace"]
        AdminUI["Admin Screens"]
    end

    subgraph EDGE["Edge Layer"]
        HTTPS["HTTPS / Reverse Proxy"]
    end

    subgraph APP["Application Layer (Spring Boot REST API)"]
        Auth["Auth & Roles"]
        Enq["Enquiries & Appointments"]
        Book["Bookings & Lifecycle"]
        Task["Crew & Production Tasks"]
        Equip["Equipment Register & Allocation"]
        Pay["Payment Tracking"]
        Deliv["Media Delivery"]
        Rev["Reviews"]
        Notif["Notifications"]
        Rep["Reports & Audit"]
    end

    subgraph DATA["Data Layer"]
        MySQL[("MySQL 8")]
        Store[("S3 / Cloudinary Object Storage")]
        Backup[("Daily Backups")]
    end

    subgraph EXT["Integration Layer"]
        SMTP["SMTP Email"]
        Gateway["Payment Gateway (later phase)"]
    end

    Portal --> HTTPS
    Staff --> HTTPS
    AdminUI --> HTTPS
    HTTPS --> Auth
    HTTPS --> Enq
    HTTPS --> Book
    HTTPS --> Task
    HTTPS --> Equip
    HTTPS --> Pay
    HTTPS --> Deliv
    HTTPS --> Rev
    HTTPS --> Rep

    Auth --> Enq
    Enq --> Book
    Book --> Task
    Book --> Equip
    Book --> Pay
    Book --> Deliv
    Deliv --> Rev
    Book --> Notif
    Enq --> Notif
    Deliv --> Notif

    Auth <--> MySQL
    Enq <--> MySQL
    Book <--> MySQL
    Task <--> MySQL
    Equip <--> MySQL
    Pay <--> MySQL
    Deliv <--> MySQL
    Rev <--> MySQL
    Notif <--> MySQL
    Rep <--> MySQL

    Deliv <--> Store
    MySQL --> Backup
    Notif --> SMTP
    Pay -.-> Gateway
```

## 4. Core Application Modules
1.  **Authentication & Role Management**: Sign-in, password hashing (BCrypt), JWT issuing, RBAC for Admin/Owner, Staff (Receptionist, Photographer, Videographer, Editor, Accountant) and Client.
2.  **Client Profiles**: Client contact details, preferences, notes and service history.
3.  **Enquiries & Appointments**: Enquiry capture with unique reference; consultation requests that staff approve, reject or reschedule.
4.  **Bookings & Lifecycle**: Converts an accepted enquiry into a booking and enforces the status flow `ENQUIRY → CONSULTATION → CONFIRMED → PRODUCTION → EDITING → READY_FOR_REVIEW → COMPLETED` (plus `CANCELLED`).
5.  **Crew & Production Tasks**: Crew assignment with roles and deadlines; preparation/shoot/editing/delivery checklists; staff availability conflict checks.
6.  **Equipment Register & Allocation**: Asset register with asset codes and condition; reserve/return with overlap detection.
7.  **Payment Tracking**: Deposits, instalments and final payments (manual recording in release 1); outstanding balance calculation.
8.  **Media Delivery**: Upload to object storage or attach secure gallery link; expiring client access; delivery records.
9.  **Reviews**: Ratings/comments from the client of a completed booking.
10. **Notifications**: SMTP email and in-app alerts for appointments, booking changes and delivery.
11. **Reports & Audit Trail**: Booking totals, revenue, outstanding balances, staff workload, equipment usage; audit log of sensitive changes.

## 5. Security & Reliability Controls

### Security
*   **Transport**: HTTPS for all traffic.
*   **Authentication/Authorization**: Spring Security + JWT; method-level RBAC (`@PreAuthorize`); clients restricted to their own records.
*   **Data Protection**: BCrypt password hashing; JPA/parameterized queries to prevent SQL injection; Bean Validation on all inputs; secrets in environment variables.
*   **File Protection**: Private buckets; short-lived signed URLs; `access_expires_at` enforced server-side.
*   **Auditability**: `audit_logs` for booking, payment, equipment and permission changes.

### Reliability
*   **Data Consistency**: `@Transactional` service methods; DB-level constraints and server-side overlap checks for crew and equipment.
*   **Backups**: Daily automated MySQL backup with a documented, tested restore procedure.
*   **Large Files**: Upload size limits and retention rules; media never stored in MySQL.

## 6. Scaling Path
1.  **Phase 1 (Current)**: Dockerized Spring Boot + MySQL 8 on a single host (Render/AWS), object storage for media.
2.  **Phase 2**: Managed MySQL (e.g. AWS RDS) with automated backups and failover.
3.  **Phase 3**: Add caching and an async job queue for notifications if volume requires.
4.  **Phase 4**: Extract heavy modules (media delivery, notifications) into separate services if necessary.
