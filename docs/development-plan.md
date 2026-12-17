# Smart Studio System: 2-Developer Execution Plan

A **week-by-week plan over 12 weeks** for two developers, aligned with the project timeline in `requirements.md`, the schema in `database-design.md` and the folder structure in `fl-architecture.md`.

* **Developer 1 (Dev 1)**: Spring Boot backend, MySQL, APIs, security.
* **Developer 2 (Dev 2)**: Vue 3 frontend, UI components, state management.

---

## Phase 1: Analysis & Design (Weeks 1–2)
*Goal: Confirm scope and produce the design artifacts.*

**Week 1: Requirements & workflow**
*   **Both**: Confirm roles, the 8-step workflow, booking lifecycle and acceptance criteria. Finalize the module list.
*   **Dev 2**: Start wireframes for client portal and staff workspace.

**Week 2: Design & contracts**
*   **Dev 1**: Finalize ER diagram and `V1__init.sql` migration draft; write the API contract (OpenAPI).
*   **Dev 2**: Build the clickable UI prototype. Initialize Vue 3 + TS + Tailwind project.
*   **Deliverables**: Requirements, UI prototype, ER diagram.

---

## Phase 2: Foundation (Weeks 3–4)
*Goal: Login, role access and profiles.*

**Week 3: Scaffolding & Auth**
*   **Dev 1**: Initialize Spring Boot project and folder structure; MySQL + Flyway; `accounts` table; Spring Security + JWT; `/api/auth/*`.
*   **Dev 2**: Implement frontend structure; router with role guards; Axios interceptors; `components/ui` and `components/layout`; Login and Register pages.

**Week 4: Profiles & roles**
*   **Dev 1**: Clients and staff profile endpoints; admin account management; global exception handler.
*   **Dev 2**: Client profile page, staff directory, admin user management screens.
*   **Test**: AT-01 (role permissions).

---

## Phase 3: Enquiry & Booking (Weeks 5–6)
*Goal: Request → consultation → confirmed booking.*

**Week 5: Enquiries & appointments**
*   **Dev 1**: Service types, enquiries (unique reference code), appointment approve/reject/suggest endpoints.
*   **Dev 2**: Enquiry form, client enquiry list, staff enquiry inbox, consultation scheduling UI.
*   **Test**: AT-02, AT-03.

**Week 6: Booking conversion & lifecycle**
*   **Dev 1**: `/api/enquiries/{id}/convert`; lifecycle transition validation; audit logging of status changes.
*   **Dev 2**: Booking detail page, status timeline, client booking history, staff booking management.
*   **Test**: AT-04.

---

## Phase 4: Production Operations (Weeks 7–8)
*Goal: Crew, tasks and equipment under control.*

**Week 7: Crew & tasks**
*   **Dev 1**: Crew assignment with staff-overlap check (transactional, 409 on conflict); production task endpoints.
*   **Dev 2**: Crew assignment UI, task board/checklists, "My Tasks" workspace for crew.
*   **Test**: AT-05.

**Week 8: Equipment**
*   **Dev 1**: Equipment register; allocation/return endpoints with overlap detection (`SELECT ... FOR UPDATE`).
*   **Dev 2**: Equipment table, condition updates, allocation form with conflict warnings.
*   **Test**: AT-06.

---

## Phase 5: Payments & Delivery (Weeks 9–10)
*Goal: Money tracked, media delivered, feedback captured.*

**Week 9: Payments & notifications**
*   **Dev 1**: Payment records, outstanding balance calculation; SMTP email service and in-app notifications.
*   **Dev 2**: Payment ledger and balance card (staff + client progress view); notification bell.
*   **Test**: AT-07.

**Week 10: Media delivery & reviews**
*   **Dev 1**: S3/Cloudinary integration; delivery upload, signed URLs, expiry enforcement; review endpoints with eligibility check.
*   **Dev 2**: Upload panel, protected gallery access page, rating/feedback forms and staff feedback view.
*   **Test**: AT-08, AT-09.

---

## Phase 6: Reports, Testing & Release (Weeks 11–12)

**Week 11: Reports & testing**
*   **Dev 1**: Report endpoints (totals, revenue, outstanding, workload, equipment usage); audit log endpoint; unit tests (JUnit/Mockito) for lifecycle, overlap and balance logic.
*   **Dev 2**: Admin dashboard charts (e.g. Chart.js); Playwright end-to-end tests for all acceptance scenarios; responsive/browser checks.
*   **Both**: Security review (role leakage, file access) and usability testing.

**Week 12: Deployment & handover**
*   **Dev 1**: Dockerize backend; deploy to AWS/Render; configure daily MySQL backup and test restore.
*   **Dev 2**: Production frontend build and hosting; write user guide.
*   **Both**: Live testing, user training, test report.

---

### Tips for Collaboration
1. **API Contracts First**: Agree on JSON formats in OpenAPI before coding; share via Swagger UI.
2. **Mock Data**: Dev 2 can use mocked responses (e.g. MSW) until endpoints land.
3. **Daily Sync**: 10-minute standup: yesterday, today, blockers.
4. **Branching**: Feature branches per module, pull-request reviews, merge to `main` only when tests pass.
