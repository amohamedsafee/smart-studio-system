import api from '@/core/api/axios';

export interface CrewDto {
  crewId: number;
  bookingId: number;
  staffId: number;
  staffName: string;
  crewRole: string;
  startAt: string;
  endAt: string;
  deadlineAt: string | null;
}

export interface TaskDto {
  taskId: number;
  bookingId: number;
  bookingRef: string;
  assignedStaffId: number | null;
  assigneeName: string;
  taskName: string;
  phase: 'PREPARATION' | 'SHOOT' | 'EDITING' | 'DELIVERY';
  dueAt: string | null;
  priority: 'LOW' | 'MEDIUM' | 'HIGH';
  status: 'TODO' | 'IN_PROGRESS' | 'DONE';
}

export interface EquipmentDto {
  equipmentId: number;
  assetCode: string;
  itemName: string;
  category: string;
  conditionStatus: 'GOOD' | 'NEEDS_REPAIR' | 'DAMAGED' | 'RETIRED';
  purchaseDate: string | null;
}

export interface AllocationDto {
  allocationId: number;
  equipmentId: number;
  assetCode: string;
  itemName: string;
  bookingId: number;
  issuedAt: string;
  returnedAt: string | null;
  conditionOnReturn: string | null;
}

export interface DeliveryDto {
  deliveryId: number;
  bookingId: number;
  storageUrl: string;
  accessExpiresAt: string;
  deliveryStatus: 'UPLOADED' | 'DELIVERED' | 'EXPIRED' | 'REVOKED';
}

export const operationsApi = {
  // Crew & Tasks
  listCrew: (bookingId: number) => api.get<CrewDto[]>(`/bookings/${bookingId}/crew`).then((r) => r.data),
  assignCrew: (bookingId: number, payload: { staffId: number; crewRole: string; startAt: string; endAt: string }) =>
    api.post<CrewDto>(`/bookings/${bookingId}/crew`, payload).then((r) => r.data),
  listTasks: (bookingId: number) => api.get<TaskDto[]>(`/bookings/${bookingId}/tasks`).then((r) => r.data),
  createTask: (
    bookingId: number,
    payload: { assignedStaffId?: number; taskName: string; phase: TaskDto['phase']; priority: TaskDto['priority'] }
  ) => api.post<TaskDto>(`/bookings/${bookingId}/tasks`, payload).then((r) => r.data),
  myTasks: () => api.get<TaskDto[]>('/tasks/me').then((r) => r.data),
  updateTaskStatus: (taskId: number, status: TaskDto['status']) =>
    api.patch<TaskDto>(`/tasks/${taskId}`, { status }).then((r) => r.data),

  // Equipment
  listEquipment: () => api.get<EquipmentDto[]>('/equipment').then((r) => r.data),
  registerEquipment: (payload: { assetCode: string; itemName: string; category: string; purchaseDate?: string }) =>
    api.post<EquipmentDto>('/equipment', payload).then((r) => r.data),
  updateEquipmentCondition: (id: number, conditionStatus: EquipmentDto['conditionStatus']) =>
    api.put<EquipmentDto>(`/equipment/${id}`, { conditionStatus }).then((r) => r.data),
  listBookingEquipment: (bookingId: number) =>
    api.get<AllocationDto[]>(`/bookings/${bookingId}/equipment`).then((r) => r.data),
  allocateEquipment: (bookingId: number, payload: { equipmentId: number; issuedAt: string; endAt: string }) =>
    api.post<AllocationDto>(`/bookings/${bookingId}/equipment`, payload).then((r) => r.data),
  returnEquipment: (allocationId: number, conditionOnReturn = 'GOOD') =>
    api.post<AllocationDto>(`/allocations/${allocationId}/return`, { conditionOnReturn }).then((r) => r.data),

  // Payments
  getPayments: (bookingId: number) => api.get(`/bookings/${bookingId}/payments`).then((r) => r.data),
  recordPayment: (bookingId: number, payload: { amount: number; method: string; referenceNo?: string }) =>
    api.post(`/bookings/${bookingId}/payments`, payload).then((r) => r.data),

  // Media Delivery & Reviews
  listDeliveries: (bookingId: number) => api.get<DeliveryDto[]>(`/bookings/${bookingId}/deliveries`).then((r) => r.data),
  createDelivery: (bookingId: number, payload: { storageUrl: string; accessExpiresAt: string }) =>
    api.post<DeliveryDto>(`/bookings/${bookingId}/deliveries`, payload).then((r) => r.data),
  getDeliveryAccess: (deliveryId: number) =>
    api.get<{ signedUrl: string; expiresAt: string }>(`/deliveries/${deliveryId}/access`).then((r) => r.data),
  submitReview: (bookingId: number, payload: { rating: number; comments?: string }) =>
    api.post(`/bookings/${bookingId}/review`, payload).then((r) => r.data),
  listReviews: () => api.get('/reviews').then((r) => r.data),

  // Notifications & Reports
  listNotifications: () => api.get('/notifications').then((r) => r.data),
  markNotificationRead: (id: number) => api.patch(`/notifications/${id}/read`).then((r) => r.data),
  getReportSummary: () => api.get('/reports/summary').then((r) => r.data),
  getOutstandingReport: () => api.get('/reports/outstanding').then((r) => r.data),
  getAuditLogs: () => api.get('/audit-logs').then((r) => r.data),
};
