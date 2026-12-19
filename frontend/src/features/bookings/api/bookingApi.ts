import api from '@/core/api/axios';
import type { BookingStatus } from '@/core/constants/studio';

export interface BookingDto {
  bookingId: number;
  enquiryId: number;
  enquiryReferenceCode: string;
  referenceCode: string;
  clientName: string;
  serviceTypeTitle: string;
  confirmedAt: string;
  eventDate: string;
  venue: string;
  agreedAmount: number;
  status: BookingStatus;
}

export const bookingApi = {
  convertEnquiry: (enquiryId: number, payload: { eventDate: string; venue: string; agreedAmount: number }) =>
    api.post<BookingDto>(`/enquiries/${enquiryId}/convert`, payload).then((r) => r.data),
  listBookings: (status?: BookingStatus) =>
    api.get<BookingDto[]>('/bookings', { params: status ? { status } : {} }).then((r) => r.data),
  getBooking: (id: number) => api.get<BookingDto>(`/bookings/${id}`).then((r) => r.data),
  transitionStatus: (id: number, status: BookingStatus) =>
    api.patch<BookingDto>(`/bookings/${id}/status`, { status }).then((r) => r.data),
  cancelBooking: (id: number) => api.post<BookingDto>(`/bookings/${id}/cancel`).then((r) => r.data),
};
