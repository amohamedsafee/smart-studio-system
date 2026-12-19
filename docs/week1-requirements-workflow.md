# Week 1 Deliverable: Requirements, Workflow & Module Confirmation

**Project:** Smart Studio Booking & Operations Management System (CHĒ STUDIO)  
**Phase:** Phase 1 — Analysis & Design (Week 1)  
**Status:** Confirmed & Aligned with `requirements.md`, `architecture.md`, `database-design.md`, `api-plan.md`, and `fl-architecture.md`

---

## 1. Confirmed User Roles & Access Matrix

The system enforces **7 distinct roles** (`accounts.role`), grouped into three workspace tiers:

| Role | Tier | Primary Responsibilities | Key Access Scope |
| :--- | :--- | :--- | :--- |
| `ADMIN` | Admin / Owner | Full system oversight, user/role management, service catalog, reports, audit logs | All endpoints & screens (`/admin/*`, `/staff/*`) |
| `RECEPTIONIST` | Staff | Enquiry triage, consultation scheduling, client profiles, booking conversion | Enquiries, appointments, clients, bookings |
| `PHOTOGRAPHER` | Staff | View assigned shoots, update shoot tasks, upload/deliver media, check equipment | My Tasks, assigned bookings, equipment view, deliveries |
| `VIDEOGRAPHER` | Staff | View assigned shoots, update shoot tasks, upload/deliver media, check equipment | My Tasks, assigned bookings, equipment view, deliveries |
| `EDITOR` | Staff | Manage editing checklists, upload final media, set delivery links | My Tasks, editing tasks, media deliveries |
| `ACCOUNTANT` | Staff | Record deposits/instalments/final payments, handle refunds, revenue reports | Payments ledger, outstanding balances, revenue reports |
| `CLIENT` | Client | Submit enquiries, request consultations, track bookings/payments, access gallery, submit reviews | Own profile, own enquiries, own bookings, own deliveries & reviews (`/client/*`) |

**Security Rule:** Clients are strictly isolated to their own records (`client_id` / ownership check). Staff roles access only the Staff Workspace (`/staff/*`), with `ADMIN`-only guards on `/admin/*` (user management, audit logs, full reports).

---

## 2. Confirmed 8-Step Main Workflow

| Step | Process | Actor(s) | System Action & State Change |
| :--- | :--- | :--- | :--- |
| **1** | **Client submits enquiry** | Client (or Receptionist on behalf of client) | Create/identify `CLIENT` record; generate unique `ENQUIRY` reference code (`status = NEW`). |
| **2** | **Staff reviews request** | Receptionist / Admin | Review enquiry (`IN_REVIEW`), request missing info, or handle `APPOINTMENT` (`REQUESTED` → `APPROVED` / `RESCHEDULE_SUGGESTED` / `REJECTED`). Enquiry moves to `CONSULTATION`. |
| **3** | **Studio confirms booking** | Receptionist / Admin | Mark enquiry `ACCEPTED` and call `/api/enquiries/{id}/convert` to create `BOOKING` with agreed service, event date, venue, and `agreed_amount` (`status = CONFIRMED`). |
| **4** | **Prepare job** | Admin / Receptionist | Create `JOB_TASKS` (`PREPARATION` phase), assign `BOOKING_CREW` (with staff overlap check → `409` on conflict), and allocate `EQUIPMENT` (with `SELECT ... FOR UPDATE` overlap check → `409` on conflict). |
| **5** | **Complete shoot** | Photographer / Videographer | Transition booking `CONFIRMED → PRODUCTION`; crew updates `SHOOT` tasks (`TODO → IN_PROGRESS → DONE`) and records shoot notes; equipment returned with condition check. |
| **6** | **Editing** | Editor | Transition booking `PRODUCTION → EDITING`; assign/complete `EDITING` phase tasks and track deadlines. |
| **7** | **Deliver media** | Editor / Staff | Upload final media to S3/Cloudinary or attach secure gallery link (`DELIVERIES`), set `access_expires_at`, transition booking `EDITING → READY_FOR_REVIEW`, and notify client via email + in-app alert. |
| **8** | **Close booking** | Accountant / Client / Admin | Record final `PAYMENT` (`PAID`, outstanding balance = `0`), transition booking `READY_FOR_REVIEW → COMPLETED`, and unlock `REVIEW` submission for the client. |

---

## 3. Confirmed Booking & Enquiry Lifecycle

To keep `requirements.md` (FR-06) and `database-design.md` aligned, the lifecycle spans **Enquiry**, **Appointment**, and **Booking** state machines:

### 3.1 Enquiry Status Flow (`enquiries.status`)
`NEW` → `IN_REVIEW` → `CONSULTATION` → `ACCEPTED` (converts to Booking) | `REJECTED` | `CLOSED`

### 3.2 Consultation Appointment Flow (`appointments.status`)
`REQUESTED` → `APPROVED` | `RESCHEDULE_SUGGESTED` | `REJECTED` → `COMPLETED`

### 3.3 Booking Status Flow (`bookings.status`)
```text
CONFIRMED ──► PRODUCTION ──► EDITING ──► READY_FOR_REVIEW ──► COMPLETED
    │             │             │                │
    └─────────────┴─────────────┴────────────────┴──► CANCELLED
```
*Every booking status transition is validated server-side against an allowed-transition map and recorded in `audit_logs`.*

---

## 4. Confirmed Acceptance Criteria (`AT-01` to `AT-09`)

| ID | Scenario | Precondition | Pass Condition |
| :--- | :--- | :--- | :--- |
| **AT-01** | Role permissions | Authenticated users with `CLIENT`, `STAFF`, `ADMIN` roles | `CLIENT` receives `403` on staff/admin routes and cannot view another client's data; staff cannot access `ADMIN`-only endpoints. |
| **AT-02** | Enquiry submission | Valid client session & active `service_type` | `POST /api/enquiries` returns `201 Created` with a unique `reference_code` and `status = NEW`. |
| **AT-03** | Appointment decision | Existing `REQUESTED` appointment | Staff can approve (`APPROVED`), reject (`REJECTED`), or suggest a new time (`RESCHEDULE_SUGGESTED`); client sees updated status and notification. |
| **AT-04** | Booking workflow | `ACCEPTED` enquiry | `POST /api/enquiries/{id}/convert` creates a `CONFIRMED` booking; valid `PATCH /api/bookings/{id}/status` transitions succeed and write to `audit_logs`; invalid transitions return `400`. |
| **AT-05** | Crew task | Staff assigned to a booking task | Assigned staff can update task status (`TODO → IN_PROGRESS → DONE`) via `PATCH /api/tasks/{id}`; overlapping crew assignment returns `409 Conflict`. |
| **AT-06** | Equipment conflict | Equipment item already allocated for overlapping window | Attempting to allocate the same item for an overlapping `[issued_at, returned_at]` returns `409 Conflict` and UI displays conflict warning. |
| **AT-07** | Payment balance | Confirmed booking with `agreed_amount` | `outstanding = agreed_amount - SUM(PAID payments)`; `PENDING`, `FAILED`, or `REFUNDED` payments do not reduce outstanding balance. |
| **AT-08** | Media privacy | Delivery created with `access_expires_at` | Only authorized staff and the owning client can fetch signed URL (`GET /api/deliveries/{id}/access`); other clients or expired links receive `403 Forbidden`. |
| **AT-09** | Feedback | Booking in `COMPLETED` status | Owning client submits 1–5 rating and comment via `POST /api/bookings/{id}/review` (max 1 review per booking); staff/admin can view it in `/api/reviews`. |

---

## 5. Finalized Module List

### 5.1 Backend Modules (`backend/src/main/java/com/smartstudio/modules/`)
1. **`auth`** — Registration, login, JWT issuing, logout/token handling.
2. **`accounts`** — User accounts, role assignment, active/inactive status.
3. **`clients`** — Client profiles, contact preferences, notes, service history.
4. **`enquiries`** — Service types catalog and enquiry capture with unique reference codes.
5. **`appointments`** — Consultation requests, approve/reject/reschedule decisions.
6. **`bookings`** — Enquiry-to-booking conversion, lifecycle state machine, cancellations.
7. **`staff`** — Staff profiles, availability, crew assignments with overlap detection.
8. **`tasks`** — Production checklists (`PREPARATION`, `SHOOT`, `EDITING`, `DELIVERY`), "My Tasks".
9. **`equipment`** — Asset register, condition tracking, allocation/return with `SELECT ... FOR UPDATE` overlap checks.
10. **`payments`** — Deposit/instalment/final payment recording, refund status, derived outstanding balance.
11. **`deliveries`** — S3/Cloudinary upload, signed URLs, expiry/revocation enforcement.
12. **`reviews`** — Post-completion client ratings and comments.
13. **`notifications`** — SMTP email + in-app notification bell.
14. **`reports`** — Summary metrics, revenue, outstanding balances, staff workload, equipment usage, and `audit_logs`.

### 5.2 Frontend Modules (`frontend/src/features/` & `pages/`)
1. **`auth`** — Login, Register, role-guarded routing (`ClientLayout` vs `StaffLayout`).
2. **`enquiries`** — Public/Client Enquiry Form, Client Enquiry List, Staff Enquiry Inbox.
3. **`appointments`** — Consultation Request modal/form, Staff Appointment Calendar & Decision actions.
4. **`bookings`** — Booking Detail view, 6-stage Status Timeline, Client Booking History, Staff Booking Management.
5. **`production`** — Crew Assignment panel, Task Board / Checklists, "My Tasks" workspace.
6. **`equipment`** — Equipment Register table, Condition editor, Allocation modal with conflict warnings.
7. **`payments`** — Payment Ledger, Record Payment form (Accountant/Admin), Balance Progress Card.
8. **`deliveries`** — Staff Upload & Expiry Panel, Client Protected Gallery Access page.
9. **`reviews`** — Client Rating & Feedback form, Staff Feedback list.
10. **`admin-dashboard`** — Admin KPIs, Chart.js reports, User Management, Audit Log viewer.
