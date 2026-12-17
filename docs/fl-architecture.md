# Smart Studio System: Folder Architecture

This document outlines the folder structure for the **Frontend (Vue 3 + TypeScript)** and **Backend (Java Spring Boot)**.

The architecture follows a **Feature-Based (Modular)** approach: code is grouped by business domain (enquiries, bookings, equipment...) rather than technical role. This keeps the codebase maintainable and lets a module be extracted into its own service later.

---

## 1. High-Level Project Structure

```text
smart-studio-system/
├── backend/                # Java Spring Boot API
├── frontend/               # Vue 3 web application
├── docs/                   # Documentation (Requirements, Architecture, APIs, etc.)
├── .gitignore
└── README.md
```

---

## 2. Backend Architecture (Spring Boot)

```text
backend/
├── src/
│   ├── main/
│   │   ├── java/com/smartstudio/
│   │   │   ├── SmartStudioApplication.java   # Entry point
│   │   │   ├── config/                # Security, CORS, OpenAPI, storage config
│   │   │   ├── core/                  # Core utilities
│   │   │   │   ├── exception/         # Custom exceptions + @ControllerAdvice handler
│   │   │   │   ├── security/          # JWT filter, UserDetailsService, role guards
│   │   │   │   └── util/              # Reference-code generator, date helpers
│   │   │   │
│   │   │   ├── modules/               # 🌟 FEATURE MODULES (Domain Driven)
│   │   │   │   ├── auth/              # Login, register, JWT issuing
│   │   │   │   ├── accounts/          # Accounts, roles
│   │   │   │   ├── clients/           # Client profiles
│   │   │   │   ├── enquiries/         # Service types + enquiries
│   │   │   │   ├── appointments/      # Consultation scheduling
│   │   │   │   ├── bookings/          # Booking conversion + lifecycle
│   │   │   │   │   ├── BookingController.java
│   │   │   │   │   ├── BookingService.java      # Lifecycle rules, conversion
│   │   │   │   │   ├── BookingRepository.java   # Spring Data JPA
│   │   │   │   │   ├── Booking.java             # JPA entity
│   │   │   │   │   └── dto/                     # Request/response DTOs
│   │   │   │   ├── staff/             # Staff profiles, availability, crew assignment
│   │   │   │   ├── tasks/             # Production tasks / checklists
│   │   │   │   ├── equipment/         # Register + allocation (overlap detection)
│   │   │   │   ├── payments/          # Payment records, balance calculation
│   │   │   │   ├── deliveries/        # Media handover, expiry
│   │   │   │   ├── reviews/           # Client feedback
│   │   │   │   ├── notifications/     # Email + in-app
│   │   │   │   └── reports/           # Dashboards + audit logs
│   │   │   │
│   │   │   └── thirdparty/            # External integrations
│   │   │       ├── storage/           # S3 / Cloudinary wrapper
│   │   │       └── email/             # SMTP sender
│   │   │
│   │   └── resources/
│   │       ├── application.yml        # Config (values from env vars)
│   │       └── db/migration/          # Flyway SQL migrations (V1__init.sql ...)
│   │
│   └── test/java/com/smartstudio/     # JUnit + Mockito unit/integration tests
│
├── .env.example
├── pom.xml (or build.gradle)
├── Dockerfile
└── README.md
```

### Backend Design Rules:
- **Controllers (`*Controller`)**: Define HTTP endpoints, accept DTOs, call the service, return responses. No business logic.
- **Services (`*Service`)**: Core business logic and `@Transactional` boundaries (lifecycle transitions, overlap checks, balance calculation). Unaware of HTTP.
- **Repositories (`*Repository`)**: The only layer that talks to MySQL (Spring Data JPA / custom queries).
- **Entities & DTOs**: Entities map tables; DTOs shape API input/output. Entities are never returned directly.
- **Modules** only call other modules through their service interfaces, never their repositories.

---

## 3. Frontend Architecture (Vue 3 + TypeScript)

```text
frontend/
├── public/                    # Static assets (favicon, index.html assets)
├── src/
│   ├── main.ts                # Vue entry point
│   ├── App.vue                # Root component
│   │
│   ├── assets/                # Global styles, fonts, icons
│   │   ├── styles/            # Tailwind config / global CSS
│   │   └── images/
│   │
│   ├── core/                  # Global application configuration
│   │   ├── api/               # Axios instance & interceptors (JWT)
│   │   ├── constants/         # ROLES, BOOKING_STATUSES, etc.
│   │   └── router/            # Vue Router + role-based guards
│   │
│   ├── components/            # 🌟 SHARED/DUMB COMPONENTS
│   │   ├── ui/                # Buttons, Inputs, Modals, Tables, Badges
│   │   └── layout/            # Navbar, Sidebar, ClientLayout, StaffLayout
│   │
│   ├── features/              # 🌟 FEATURE MODULES (Smart components)
│   │   ├── auth/              # components/, composables/, api/
│   │   ├── enquiries/         # EnquiryForm, EnquiryList
│   │   ├── appointments/      # ConsultationRequest, AppointmentCalendar
│   │   ├── bookings/          # BookingDetail, StatusTimeline
│   │   ├── production/        # CrewAssignment, TaskBoard, Checklist
│   │   ├── equipment/         # EquipmentTable, AllocationForm
│   │   ├── payments/          # PaymentLedger, BalanceCard
│   │   ├── deliveries/        # UploadPanel, GalleryAccess
│   │   ├── reviews/           # RatingForm, FeedbackList
│   │   └── admin-dashboard/   # Reports and charts
│   │
│   ├── pages/                 # Route-level views (thin)
│   │   ├── client/            # Dashboard, MyBookings, NewEnquiry, Gallery
│   │   ├── staff/             # Enquiries, Calendar, MyTasks, Equipment
│   │   └── admin/             # Users, Reports, AuditLog
│   │
│   ├── composables/           # Global shared composables (useToast, useRole)
│   ├── stores/                # Pinia stores (auth, notifications)
│   └── utils/                 # Date, currency formatting
│
├── tests/e2e/                 # Playwright end-to-end tests
├── .env.example
├── package.json
├── vite.config.ts
├── tailwind.config.ts
└── README.md
```

### Frontend Design Rules:
- **`components/ui/`**: Reusable "dumb" components; props in, events out; no data fetching.
- **`features/`**: Smart components that fetch data, use Pinia stores and handle interactions.
- **`pages/`**: Thin; compose feature components into a layout.
- **Separate workspaces**: Client portal and staff workspace use different layouts and route trees, guarded by role.
- **API Calls**: Centralized in `features/{feature}/api/` and `core/api/`, never inline in components.

---

## 4. Why this is Suitable
1. **Scalability**: Feature grouping keeps growth manageable.
2. **Microservices Ready**: A module (e.g. `deliveries`) can be lifted out with its boundaries intact.
3. **Team Collaboration**: Two developers work on separate features with minimal merge conflicts.
4. **Testability**: Service-layer logic is unit-testable with Mockito; UI flows with Playwright.
