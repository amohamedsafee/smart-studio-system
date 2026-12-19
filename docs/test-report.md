# STUDIO 99 — Acceptance & Verification Test Report

## 1. Automated Backend Acceptance Tests (`mvn test -B`)
Executed against Spring Boot 3.4.3 + Spring Security + JPA (H2 in MySQL compatibility mode):

| Test Suite | Acceptance IDs | Scope | Result |
| :--- | :--- | :--- | :--- |
| `At01RolePermissionsTest` | `AT-01` | Unauthenticated `401`, `CLIENT` `403` on staff/admin routes, `RECEPTIONIST` `403` on admin routes, `ADMIN` `200` | **4 / 4 Passed** |
| `At02To04WorkflowTest` | `AT-02`, `AT-03`, `AT-04` | Enquiry `ENQ-*` creation, consultation `RESCHEDULE_SUGGESTED`, booking conversion, valid transition + audit log, invalid transition `400` | **1 / 1 Passed** |
| `At05To09OperationsTest` | `AT-05`, `AT-06`, `AT-07`, `AT-08`, `AT-09` | Crew overlap `409`, task completion, equipment overlap `409`, derived payment balance, media signed URL & `403` privacy check, `COMPLETED` review eligibility | **1 / 1 Passed** |

**Total Backend Tests:** `6 passed, 0 failed, 0 errors, 0 skipped` (`BUILD SUCCESS`).

## 2. Frontend TypeScript & Production Build (`npm run build`)
- Command: `vue-tsc --noEmit && vite build`
- Result: Passed with exit code `0` (`dist/` bundle generated cleanly).

## 3. End-to-End Test Spec
- Playwright acceptance suite authored at `frontend/tests/e2e/studio-acceptance.spec.ts` covering `AT-02`, `AT-03`, `AT-06`, and Admin Reports.
