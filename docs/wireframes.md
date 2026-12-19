# Week 1 Deliverable: UI Wireframes — Client Portal & Staff Workspace

**UI Design Reference:** `frontend/sample.jsx` (**CHĒ STUDIO** — Editorial Minimalist Studio Aesthetic)  
**Target Stack:** Vue 3 + TypeScript + Tailwind CSS (`fl-architecture.md`)

---

## 1. Visual Language & Design Tokens (from `sample.jsx`)

To ensure the Client Portal and Staff Workspace feel like one cohesive product with the public CHĒ STUDIO landing page:
- **Brand Identity:** `PORTRAITS BY CHĒ STUDIO` badge in the top bar.
- **Color Palette:**
  - Canvas / Background: Warm Ivory (`#FAF8F5`) and Soft Stone (`#F3F0EA`)
  - Surface / Cards: Crisp White (`#FFFFFF`) with hairline borders (`#E5E1D8`)
  - Primary Ink / Actions: Deep Charcoal (`#1A1917`)
  - Muted Text: Warm Gray (`#6E6C66`)
  - Semantic Status Badges:
    - `CONFIRMED` / `APPROVED` / `PAID` / `DONE`: Sage Green (`#E8F3EC` / `#1E6B3A`)
    - `CONSULTATION` / `IN_PROGRESS` / `RESCHEDULE_SUGGESTED`: Warm Amber (`#FDF4E3` / `#9A6312`)
    - `PRODUCTION` / `EDITING` / `READY_FOR_REVIEW`: Slate Blue (`#EBF2FA` / `#1F558C`)
    - `CANCELLED` / `REJECTED` / `EXPIRED` / `409 CONFLICT`: Terracotta Red (`#FBEAE9` / `#9E2A2B`)
- **UI Patterns from `sample.jsx`:**
  - Pill-shaped primary buttons (`BOOK A SESSION →`, `EXPLORE SERVICES →`) with circular arrow badges.
  - Numbered list indicators (`01`, `02`, `03`) for workflow steps and checklists.
  - Filter pill bars (`ALL`, `NEW`, `CONSULTATION`, `CONFIRMED`, `PRODUCTION`, `EDITING`, `COMPLETED`).
  - Clean 1px-bordered metric cards (`stats-grid` pattern) and testimonial/review cards.

---

## 2. Workspace Architecture & Navigation

The application splits into **two separate authenticated layouts** guarded by Vue Router role middleware:

```text
/                       ──► Public Landing (sample.jsx aesthetic) + Login / Register
├── /client/*           ──► ClientLayout (Role: CLIENT)
│   ├── /client/dashboard
│   ├── /client/enquiries
│   ├── /client/enquiries/new
│   ├── /client/bookings
│   ├── /client/bookings/:id
│   ├── /client/gallery/:bookingId
│   └── /client/profile
│
└── /staff/*            ──► StaffLayout (Roles: ADMIN, RECEPTIONIST, PHOTOGRAPHER, VIDEOGRAPHER, EDITOR, ACCOUNTANT)
    ├── /staff/dashboard
    ├── /staff/enquiries            (Receptionist / Admin)
    ├── /staff/appointments         (Receptionist / Admin)
    ├── /staff/bookings             (All Staff)
    ├── /staff/bookings/:id         (All Staff — Crew, Tasks, Equipment, Payments, Delivery tabs)
    ├── /staff/my-tasks             (Photographer / Videographer / Editor)
    ├── /staff/equipment            (All Staff / Admin)
    ├── /staff/payments             (Accountant / Admin)
    ├── /staff/reviews              (Staff / Admin)
    └── /admin/*                    (ADMIN only: /admin/users, /admin/reports, /admin/audit-logs)
```

---

## 3. Client Portal Wireframes (`ClientLayout`)

### 3.1 Client Shell & Dashboard (`/client/dashboard`)
**Top Navbar:** `PORTRAITS BY CHĒ STUDIO` logo | Nav links (`Dashboard`, `My Enquiries`, `My Bookings`, `Profile`) | Notification Bell (unread badge) | Client Avatar + `Sign Out` | Primary Pill CTA: `NEW ENQUIRY →`

```text
+-----------------------------------------------------------------------------------+
| [CHĒ STUDIO]    Dashboard   My Enquiries   My Bookings   Profile   [Bell(2)] [CTA]|
+-----------------------------------------------------------------------------------+
| Welcome back, Santhosh                                     [ + BOOK A SESSION → ] |
| Track your enquiries, upcoming shoots, payments, and delivered galleries.         |
+-----------------------------------------------------------------------------------+
| +-------------------+ +-------------------+ +-------------------+ +-------------+ |
| | 01 ACTIVE ENQUIRY | | 02 UPCOMING SHOOT | | 03 BALANCE DUE    | | 04 GALLERY  | |
| | ENQ-2026-041      | | 18 Jan 2027       | | LKR 45,000        | | 1 Ready     | |
| | Consultation Req. | | Couple Portraits  | | 50% Paid          | | Expires 14d | |
| +-------------------+ +-------------------+ +-------------------+ +-------------+ |
+-----------------------------------------------------------------------------------+
| CURRENT BOOKING TIMELINE (BK-2026-108 — Couple Portraits)                         |
| (●) Confirmed ── (●) Production ── (◉) Editing ── (○) Ready for Review ── (○) Done|
+-----------------------------------------------------------------------------------+
| RECENT ENQUIRIES & APPOINTMENTS                  | ACTION REQUIRED                |
| • ENQ-2026-041 | Fashion Shoot | RESCHEDULED     | [!] Confirm suggested slot     |
|   Staff suggested: 22 Dec, 2:00 PM [Accept][New] |     22 Dec @ 2:00 PM           |
| • ENQ-2026-038 | Individual    | ACCEPTED        | [★] Leave review for BK-094    |
+-----------------------------------------------------------------------------------+
```

### 3.2 New Enquiry & Consultation Request (`/client/enquiries/new`)
- **Form Fields:**
  - Service Type dropdown (`GET /api/service-types` — Individual, Couple, Family, Creative, Fashion, Corporate)
  - Preferred Event Date & Venue
  - Event Details / Notes
  - Enquiry Source (Website / Referral / Social)
  - Optional Toggle: *"Request a studio consultation appointment"* → Date & Time Slot picker
- **Submission Result:** Displays generated `reference_code` (e.g., `ENQ-2026-042`) with `NEW` badge and link to track in `/client/enquiries`.

### 3.3 Client Booking Detail (`/client/bookings/:id`)
Tabs / Sections:
1. **6-Stage Status Timeline:** `CONFIRMED` → `PRODUCTION` → `EDITING` → `READY_FOR_REVIEW` → `COMPLETED` (read-only for client).
2. **Event Summary Card:** Reference code, service type, event date, venue, agreed amount.
3. **Payment Progress Card:**
   - Progress bar (`Paid` vs `Agreed Amount` vs `Outstanding Balance`).
   - Read-only payment ledger (`Date`, `Method`, `Reference No`, `Amount`, `Status` badge).
4. **Media Handover Card (when `READY_FOR_REVIEW` or `COMPLETED`):**
   - Shows expiry countdown (`access_expires_at`), file/gallery link button (`GET /api/deliveries/{id}/access`).
   - Expired state shows lock icon + `"Access link expired — contact studio to extend"`.
5. **Feedback Card (unlocked only when `status === 'COMPLETED'`):**
   - 5-star selector + comment box (`POST /api/bookings/{id}/review`).

### 3.4 Protected Media Gallery (`/client/gallery/:bookingId`)
- Minimalist dark/ivory editorial grid inspired by `sample.jsx` portfolio grid.
- Top bar: Booking reference, expiry timestamp banner, `Download All` / individual signed-URL download buttons.

---

## 4. Staff Workspace Wireframes (`StaffLayout`)

### 4.1 Staff Shell & Role-Aware Sidebar
**Left Sidebar (240px):**
- Brand: `CHĒ STUDIO — OPS`
- Role Pill (e.g., `RECEPTIONIST`, `PHOTOGRAPHER`, `ADMIN`)
- Navigation (filtered by role):
  - `Overview` (`/staff/dashboard`)
  - `Enquiry Inbox` (`/staff/enquiries`)
  - `Consultations` (`/staff/appointments`)
  - `Bookings` (`/staff/bookings`)
  - `My Tasks` (`/staff/my-tasks`)
  - `Equipment` (`/staff/equipment`)
  - `Payments` (`/staff/payments`) — *Accountant / Admin*
  - `Reviews` (`/staff/reviews`)
  - **Admin Section** (*Admin only*): `Users & Roles`, `Reports`, `Audit Logs`

```text
+--------------------+--------------------------------------------------------------+
| CHĒ STUDIO [OPS]   | Staff Dashboard                     [Bell(4)] [Amal (Admin)] |
|                    +--------------------------------------------------------------+
| > Overview         | +--------------+ +--------------+ +------------+ +---------+ |
|   Enquiry Inbox (5)| | NEW ENQUIRIES| | ACTIVE JOBS  | | DUE TASKS  | | OVERDUE | |
|   Consultations    | |      5       | |      12      | |     8      | | BALANCES| |
|   Bookings         | +--------------+ +--------------+ +------------+ +---------+ |
|   My Tasks (3)     +--------------------------------------------------------------+
|   Equipment        | TODAY'S SHOOTS & CONSULTATIONS                               |
|   Payments         | • 10:00 AM | Consultation: ENQ-041 (Amaya P.) | Receptionist |
|   Reviews          | • 02:00 PM | Shoot: BK-108 (Couple Portraits) | Studio A     |
|                    +--------------------------------------------------------------+
| [ADMIN]            | MY ASSIGNED TASKS                                            |
|   Users & Roles    | [ ] 01. Color grade 40 selects (BK-105) | Due: Today  | HIGH |
|   Reports          | [~] 02. Prep lighting kit (BK-108)      | Due: Tomor. | MED  |
|   Audit Logs       +--------------------------------------------------------------+
+--------------------+--------------------------------------------------------------+
```

### 4.2 Enquiry Inbox & Consultation Decision (`/staff/enquiries` & `/staff/appointments`)
- **Filter Pills:** `ALL`, `NEW`, `IN_REVIEW`, `CONSULTATION`, `ACCEPTED`, `REJECTED`.
- **Table Columns:** Reference Code, Client, Service Type, Event Date, Source, Status, Actions.
- **Slide-Over Detail Drawer:**
  - Client details & notes.
  - Consultation Appointment panel with 3 action buttons:
    - `Approve Time` (`POST /api/appointments/{id}/approve`)
    - `Suggest New Time` (`POST /api/appointments/{id}/suggest` — opens date/time picker)
    - `Reject` (`POST /api/appointments/{id}/reject`)
  - Primary Conversion CTA (when `ACCEPTED` or ready): `Convert to Booking →` (opens modal to confirm `agreed_amount`, `event_date`, `venue` → `POST /api/enquiries/{id}/convert`).

### 4.3 Booking Operations Detail (`/staff/bookings/:id`)
Header: `BK-2026-108` | Client Name | Event Date & Venue | **Status Stepper** with `Advance Status` dropdown (`PATCH /api/bookings/{id}/status`) & `Cancel` button.

5 Operational Tabs:
1. **Crew & Tasks Tab:**
   - **Assigned Crew Table:** Staff Name, Crew Role, Work Window (`start_at` – `end_at`), Deadline, Remove.
   - `Assign Crew` Modal: Select staff, role, time window. **Inline 409 Conflict Banner** if staff has an overlapping booking.
   - **Production Checklists** grouped by phase (`01 PREPARATION`, `02 SHOOT`, `03 EDITING`, `04 DELIVERY`) with status pills (`TODO`, `IN_PROGRESS`, `DONE`) and assignee.
2. **Equipment Tab:**
   - Allocated items list (`Asset Code`, `Item Name`, `Issued At`, `Return Condition`, `Mark Returned` button).
   - `Allocate Equipment` Modal: Select item + window → **409 Conflict Warning** if overlapping allocation exists.
3. **Payments Tab** (*Accountant / Admin write; Staff read*):
   - Balance summary (`Agreed Amount`, `Total Paid`, `Outstanding`).
   - `Record Payment` form (`Amount`, `Method: CASH | BANK_TRANSFER | CARD | ONLINE`, `Reference No`, `Status`).
4. **Media Delivery Tab:**
   - Drag-and-drop upload panel (S3/Cloudinary) or secure gallery URL input + `access_expires_at` picker.
   - Delivery history table with `Copy Signed Link`, `Extend Expiry`, `Revoke` actions.
5. **Audit History Tab:**
   - Chronological log of status, payment, and edit changes for this booking.

### 4.4 My Tasks Workspace (`/staff/my-tasks`)
- Focused Kanban / List view for Photographers, Videographers, and Editors.
- Filter by phase (`PREPARATION`, `SHOOT`, `EDITING`, `DELIVERY`) and priority (`HIGH`, `MEDIUM`, `LOW`).
- One-click status toggle (`TODO` → `IN_PROGRESS` → `DONE`) calling `PATCH /api/tasks/{id}`.

### 4.5 Equipment Register (`/staff/equipment`)
- Asset table: `Asset Code` (`CAM-001`), `Item Name`, `Category` (`camera`, `lens`, `lighting`, `audio`), `Condition` (`GOOD`, `NEEDS_REPAIR`, `DAMAGED`, `RETIRED`), `Current Availability`.
- Quick condition update dropdown and availability calendar check.

### 4.6 Admin Screens (`/admin/users`, `/admin/reports`, `/admin/audit-logs`)
- **Users & Roles:** Create staff accounts, toggle `is_active`, change role (`ADMIN`, `RECEPTIONIST`, `PHOTOGRAPHER`, `VIDEOGRAPHER`, `EDITOR`, `ACCOUNTANT`).
- **Reports Dashboard:** KPI cards + Chart.js charts (Monthly Revenue, Bookings by Status, Staff Workload, Equipment Utilization, Outstanding Balances table).
- **Audit Logs:** Filterable table (`Account`, `Entity`, `Action`, `Old Value → New Value`, `Timestamp`).
