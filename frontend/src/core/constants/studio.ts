export type Role =
  | 'ADMIN'
  | 'RECEPTIONIST'
  | 'PHOTOGRAPHER'
  | 'VIDEOGRAPHER'
  | 'EDITOR'
  | 'ACCOUNTANT'
  | 'CLIENT';

export type BookingStatus =
  | 'CONFIRMED'
  | 'PRODUCTION'
  | 'EDITING'
  | 'READY_FOR_REVIEW'
  | 'COMPLETED'
  | 'CANCELLED';

export type EnquiryStatus =
  | 'NEW'
  | 'IN_REVIEW'
  | 'CONSULTATION'
  | 'ACCEPTED'
  | 'REJECTED'
  | 'CLOSED';

export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'DONE';

export const BOOKING_LIFECYCLE: BookingStatus[] = [
  'CONFIRMED',
  'PRODUCTION',
  'EDITING',
  'READY_FOR_REVIEW',
  'COMPLETED',
];
