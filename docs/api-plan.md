# Smart Studio System: API Plan

## 1. Overview
The system exposes a RESTful API built with **Java Spring Boot**. It serves the Vue 3 client portal, the staff workspace and admin screens. All endpoints consume and return `application/json` (file upload uses `multipart/form-data`). Base path: `/api`.

## 2. Authentication & Authorization
Spring Security + JWT (Bearer token). Roles: `ADMIN`, `RECEPTIONIST`, `PHOTOGRAPHER`, `VIDEOGRAPHER`, `EDITOR`, `ACCOUNTANT`, `CLIENT`.

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/auth/register` | `POST` | Register a new client account | Public |
| `/api/auth/login` | `POST` | Authenticate & return JWT | Public |
| `/api/auth/logout` | `POST` | Invalidate current session client-side / token denylist | Authenticated |
| `/api/accounts/me` | `GET` | Current user profile | Authenticated |
| `/api/accounts` | `GET` / `POST` | List / create staff accounts | Admin |
| `/api/accounts/{id}/role` | `PUT` | Change role / activate / deactivate | Admin |

## 3. Client Profiles

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/clients/me` | `GET` / `PUT` | View / update own profile | Client |
| `/api/clients` | `GET` | Search clients | Staff |
| `/api/clients/{id}` | `GET` / `PUT` | Client record, notes, service history | Staff |

## 4. Service Types & Enquiries

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/service-types` | `GET` | List active services | Public |
| `/api/service-types` | `POST` / `PUT` | Manage services | Admin |
| `/api/enquiries` | `POST` | Submit enquiry (service, date, venue, notes, source) | Client / Staff |
| `/api/enquiries` | `GET` | Own enquiries (client) or all with filters (staff) | Authenticated |
| `/api/enquiries/{id}` | `GET` / `PUT` | Details / update status or info | Owner / Staff |
| `/api/enquiries/{id}/convert` | `POST` | Convert accepted enquiry into a booking (agreed amount, details) | Staff |

## 5. Consultation Appointments

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/appointments` | `POST` | Request consultation for an enquiry | Client |
| `/api/appointments` | `GET` | List appointments (own / all) | Authenticated |
| `/api/appointments/{id}/approve` | `POST` | Approve requested time | Staff |
| `/api/appointments/{id}/reject` | `POST` | Reject request | Staff |
| `/api/appointments/{id}/suggest` | `POST` | Suggest another time | Staff |

## 6. Bookings & Lifecycle

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/bookings` | `GET` | Own bookings (client) or all with filters (staff) | Authenticated |
| `/api/bookings/{id}` | `GET` | Booking detail, milestones, payment progress | Owner / Staff |
| `/api/bookings/{id}` | `PUT` | Edit / reschedule booking (changes audited) | Staff |
| `/api/bookings/{id}/status` | `PATCH` | Move through lifecycle (validated transitions) | Staff |
| `/api/bookings/{id}/cancel` | `POST` | Cancel booking | Staff |

## 7. Crew & Production Tasks

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/bookings/{id}/crew` | `GET` / `POST` | List / assign crew (role + deadline); **409** on staff overlap | Staff / Admin |
| `/api/bookings/{id}/crew/{crewId}` | `DELETE` | Remove assignment | Admin |
| `/api/bookings/{id}/tasks` | `GET` / `POST` | List / create checklist tasks | Staff |
| `/api/tasks/me` | `GET` | My assigned tasks | Staff |
| `/api/tasks/{id}` | `PATCH` | Update task progress (assignee or admin) | Staff |
| `/api/staff/availability` | `GET` | Staff availability for a date range | Staff |

## 8. Equipment

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/equipment` | `GET` / `POST` | List / register assets | Staff / Admin |
| `/api/equipment/{id}` | `GET` / `PUT` | Detail / update condition | Staff / Admin |
| `/api/equipment/{id}/availability` | `GET` | Check availability for a period | Staff |
| `/api/bookings/{id}/equipment` | `POST` | Allocate item; **409** if overlapping | Staff |
| `/api/allocations/{id}/return` | `POST` | Record return and condition | Staff |

## 9. Payments

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/bookings/{id}/payments` | `GET` | Payment history and outstanding balance | Owner / Staff |
| `/api/bookings/{id}/payments` | `POST` | Record deposit / instalment / final payment | Accountant / Admin |
| `/api/payments/{id}` | `PATCH` | Update payment status (e.g. `REFUNDED`) | Accountant / Admin |

*Online gateway checkout and webhooks are a later-phase integration.*

## 10. Media Delivery

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/bookings/{id}/deliveries` | `POST` | Upload files or attach gallery link; set expiry | Staff |
| `/api/bookings/{id}/deliveries` | `GET` | List deliveries | Owner / Staff |
| `/api/deliveries/{id}/access` | `GET` | Get short-lived signed URL (checks expiry and ownership) | Owner / Staff |
| `/api/deliveries/{id}/expiry` | `PATCH` | Extend / revoke access | Staff |

## 11. Feedback

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/bookings/{id}/review` | `POST` | Submit rating/comment for completed booking | Client (owner) |
| `/api/reviews` | `GET` | View all feedback | Staff / Admin |

## 12. Notifications

| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/notifications` | `GET` | My in-app notifications | Authenticated |
| `/api/notifications/{id}/read` | `PATCH` | Mark as read | Authenticated |

## 13. Reports & Audit
| Endpoint | Method | Description | Access |
| :--- | :--- | :--- | :--- |
| `/api/reports/summary` | `GET` | Booking totals and dashboard metrics | Admin |
| `/api/reports/revenue` | `GET` | Revenue within a date range | Admin / Accountant |
| `/api/reports/outstanding` | `GET` | Outstanding balances per booking | Admin / Accountant |
| `/api/reports/workload` | `GET` | Staff workload | Admin |
| `/api/reports/equipment-usage` | `GET` | Equipment usage | Admin |
| `/api/audit-logs` | `GET` | Audit trail with filters | Admin |

## 14. Error Handling & Status Codes
*   **200 OK**: Request succeeded.
*   **201 Created**: Resource created (enquiry, booking, allocation).
*   **400 Bad Request**: Validation failed (e.g. invalid status transition, missing field).
*   **401 Unauthorized**: Missing or invalid token.
*   **403 Forbidden**: Insufficient permission (e.g. client accessing staff route, expired media link).
*   **404 Not Found**: Resource missing or not visible to the caller.
*   **409 Conflict**: Overlapping crew assignment or equipment allocation.
*   **500 Internal Server Error**: Unexpected failure.

Standard error body: `{ "timestamp", "status", "error", "message", "path" }`. API documentation is generated with springdoc-openapi (Swagger UI).
