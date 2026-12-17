# Smart Studio Booking & Operations Management System: Requirements Specification

## 1. Executive Summary

The Smart Studio Booking & Operations Management System is a service-lifecycle and operations platform for a photography/videography studio. Its core responsibility is to centralize client enquiries, consultations, confirmed jobs, crew assignments, equipment allocation, payment tracking and final media delivery.

The system emphasizes:

1. Operational visibility across the full client journey first
2. Conflict prevention (crew, equipment) second
3. Clean, auditable data for reporting third

**Core outcome:** reduce missed enquiries, scheduling confusion, unassigned work, equipment clashes and late media delivery.

**Users:** Studio Owner, Receptionist, Photographer, Videographer, Editor, Accountant and Client.

**Out of scope for first release:** map-based transport pricing, AI quotation chatbot, automated PDF quotation engine, Redis date-hold service and native mobile app.

---

## 2. System Architecture & Tech Stack

The preferred architecture is a **3-Tier Application** delivered as a **Modular Monolith** with a responsive web client (separate client portal and staff workspace).

| Component | Technology / Approach |
|---|---|
| **Frontend** | Vue 3 + TypeScript |
| **UI Styling** | Tailwind CSS |
| **Backend** | Java Spring Boot |
| **Database** | MySQL 8 (relational, SQL-based) |
| **API Communication** | REST API (JSON) |
| **Authentication** | Spring Security + JWT |
| **Media Storage** | Amazon S3 or Cloudinary |
| **Notifications** | SMTP email + in-app alerts |
| **Testing** | JUnit, Mockito, Playwright |
| **Deployment** | Docker + AWS or Render |

---

## 3. Core Functional Requirements

| ID | Requirement | System behaviour |
|---|---|---|
| FR-01 | User accounts and roles | Secure sign-in; permissions for admin, staff and clients. |
| FR-02 | Client profiles | Create and update client contact details, preferences and service history. |
| FR-03 | Enquiry registration | Capture service type, event date, venue, contact details, notes and enquiry source. |
| FR-04 | Consultation appointments | Clients request a consultation; staff approve, reject or suggest another time. |
| FR-05 | Booking confirmation | Convert an accepted enquiry into a booking; store agreed service and amount. |
| FR-06 | Booking lifecycle | Track Enquiry, Consultation, Confirmed, Production, Editing, Ready for Review and Completed. |
| FR-07 | Crew assignment | Assign photographers, videographers and editors with roles and deadlines. |
| FR-08 | Production tasks | Create preparation, shoot, editing and delivery checklists; update task progress. |
| FR-09 | Equipment register | Record cameras, lenses, lighting, audio gear, asset codes and condition. |
| FR-10 | Equipment allocation | Reserve and return equipment; detect overlapping allocations. |
| FR-11 | Payment tracking | Record deposits, instalments, final payments, methods and outstanding balance. |
| FR-12 | Media delivery | Upload final files or secure gallery links; control client access expiry. |
| FR-13 | Customer feedback | Clients rate completed work and submit comments. |
| FR-14 | Reports | Booking totals, revenue, outstanding balances, staff workload and equipment usage. |

### 3.1 Client & Staff Features by Module

| Module | Client features | Staff / admin features |
|---|---|---|
| Client portal | Update profile; see booking history and status. | Search clients; maintain records and notes. |
| Enquiries | Submit service request and preferred consultation time. | Review requests, ask for details, schedule consultations. |
| Bookings | View confirmed event details and payment progress. | Confirm, reschedule, cancel and update booking status. |
| Production | View progress milestones. | Assign crew, create checklists, monitor deadlines. |
| Equipment | No equipment controls. | Register assets, check condition, allocate equipment. |
| Media handover | Access protected gallery/download link. | Upload files, set expiry, record delivery. |
| Feedback | Rate service and leave comments. | Review feedback and identify improvements. |

### 3.2 Business Rules

- **Client → enquiries:** one client can create many enquiries; each enquiry belongs to one client.
- **Enquiry → booking:** an enquiry may become a confirmed booking; each booking references its originating enquiry.
- **Booking → tasks / payments:** one booking has many production tasks and many payment records.
- **Outstanding balance:** agreed amount minus successful (`PAID`) payments.
- **Equipment allocation:** an item cannot be allocated to overlapping job periods.
- **Staff assignment:** staff availability is checked before saving overlapping assignments.
- **Media access:** delivery links are protected and expire automatically.
- **Review eligibility:** only the client linked to a `COMPLETED` booking can submit its review.

---

# 4. Non-Functional Requirements

| Category | Requirement |
|---|---|
| Usability | Consistent interface; common actions easy to find and complete. |
| Performance | Normal dashboard and portal pages load in approximately 3 seconds under expected usage. |
| Security | HTTPS, secure password hashing, role-based permissions, input validation, protected file access. |
| Privacy | Clients can only access their own bookings and media; staff access follows assigned roles. |
| Reliability | Daily database backup and documented recovery process. |
| Compatibility | Current Chrome, Edge, Firefox and Safari on desktop, tablet and mobile. |
| Maintainability | Modular code, API documentation, version control and automated tests. |
| Audit trail | Record important changes to bookings, payments, equipment and user permissions. |

---

# 5. Main System Workflow

| Step | Process | System action |
|---|---|---|
| 1 | Client submits enquiry | Create or identify client; generate enquiry reference. |
| 2 | Staff reviews request | Record consultation appointment or request missing information. |
| 3 | Studio confirms booking | Save agreed service, event details, amount and confirmation status. |
| 4 | Prepare job | Create checklists; assign crew and required equipment. |
| 5 | Complete shoot | Staff updates production status and records notes. |
| 6 | Editing | Assign editing tasks and track deadlines. |
| 7 | Deliver media | Upload final files or protected gallery link; notify client. |
| 8 | Close booking | Record final payment, mark completed, request feedback. |

---

# 6. Timeline (12 Weeks)

| Phase | Weeks | Deliverables |
|---|---|---|
| Analysis & design | 1–2 | Requirements, UI prototype, ER diagram |
| Foundation | 3–4 | Login, role access and profile modules |
| Enquiry & booking | 5–6 | Enquiry and booking modules |
| Production operations | 7–8 | Task and equipment modules |
| Payments & delivery | 9–10 | Payment, delivery and review modules |
| Testing & release | 11–12 | Test report, live system, user guide |

---

# 7. Acceptance Criteria

| ID | Scenario | Pass condition |
|---|---|---|
| AT-01 | Role permissions | Client cannot access staff pages or another client's data. |
| AT-02 | Enquiry submission | Valid enquiry is saved with a unique reference. |
| AT-03 | Appointment decision | Staff approve or suggest another time; client sees the result. |
| AT-04 | Booking workflow | Approved enquiry converts to booking; valid status changes work. |
| AT-05 | Crew task | Authorized staff can update and complete an assigned task. |
| AT-06 | Equipment conflict | System warns when an item is allocated for an overlapping period. |
| AT-07 | Payment balance | Outstanding balance = agreed amount − successful payments. |
| AT-08 | Media privacy | Only authorized staff and the correct client can access delivery files. |
| AT-09 | Feedback | Client can review a completed booking; staff can view feedback. |

---

# 8. Risks & Mitigation

| Risk | Impact | Mitigation |
|---|---|---|
| Incorrect booking details | Crew prepares for wrong event/venue | Validate key fields; retain edit history |
| Crew assignment overlap | Staff double-assigned | Check availability before saving |
| Equipment loss or damage | Assets unavailable/untraceable | Asset codes; issue/return condition records |
| Large media files | Slow uploads, high storage usage | Object storage, upload limits, retention rules |
| Unauthorized media access | Client privacy breach | Protected storage permissions; expiring links |
| Data loss | Booking/payment records lost | Daily automated backups; tested restores |

---

# 9. Future Phase

- Online payment gateway integration
- Map-based transport pricing, automated quotation engine, AI assistant (all out of scope for release 1)
