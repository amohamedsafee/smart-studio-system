import api from '@/core/api/axios';
import type { EnquiryStatus } from '@/core/constants/studio';

export interface ServiceTypeItem {
  serviceTypeId: number;
  title: string;
  description: string | null;
  defaultDuration: number;
  activeFlag: boolean;
}

export interface EnquiryDto {
  enquiryId: number;
  referenceCode: string;
  clientId: number;
  clientName: string;
  serviceTypeId: number;
  serviceTypeTitle: string;
  eventDate: string;
  venue: string;
  details: string | null;
  source: string | null;
  status: EnquiryStatus;
  createdAt: string;
}

export interface AppointmentDto {
  appointmentId: number;
  enquiryId: number;
  enquiryReferenceCode: string;
  staffId: number | null;
  startAt: string;
  endAt: string;
  status: 'REQUESTED' | 'APPROVED' | 'RESCHEDULE_SUGGESTED' | 'REJECTED' | 'COMPLETED';
}

export const enquiryApi = {
  listServiceTypes: () => api.get<ServiceTypeItem[]>('/service-types').then((r) => r.data),
  createEnquiry: (payload: {
    serviceTypeId: number;
    eventDate: string;
    venue: string;
    details?: string;
    source?: string;
  }) => api.post<EnquiryDto>('/enquiries', payload).then((r) => r.data),
  listEnquiries: (status?: EnquiryStatus) =>
    api.get<EnquiryDto[]>('/enquiries', { params: status ? { status } : {} }).then((r) => r.data),
  requestAppointment: (payload: { enquiryId: number; startAt: string; endAt: string }) =>
    api.post<AppointmentDto>('/appointments', payload).then((r) => r.data),
  listAppointments: () => api.get<AppointmentDto[]>('/appointments').then((r) => r.data),
  approveAppointment: (id: number) => api.post<AppointmentDto>(`/appointments/${id}/approve`).then((r) => r.data),
  rejectAppointment: (id: number) => api.post<AppointmentDto>(`/appointments/${id}/reject`).then((r) => r.data),
  suggestAppointment: (id: number, startAt: string, endAt: string) =>
    api.post<AppointmentDto>(`/appointments/${id}/suggest`, { startAt, endAt }).then((r) => r.data),
};
