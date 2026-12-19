import api from '@/core/api/axios';
import type { Role } from '@/core/constants/studio';

export interface ClientProfile {
  clientId: number;
  accountId: number;
  fullName: string;
  email: string;
  phone: string | null;
  address: string | null;
  preferredContact: string | null;
  notes: string | null;
}

export interface StaffProfile {
  staffId: number;
  accountId: number;
  fullName: string;
  email: string;
  phone: string | null;
  role: Role;
  jobTitle: string;
  skillArea: string | null;
  availabilityStatus: 'AVAILABLE' | 'BUSY' | 'ON_LEAVE';
}

export interface AccountSummary {
  accountId: number;
  fullName: string;
  email: string;
  phone: string | null;
  role: Role;
  active: boolean;
  createdAt: string;
}

export const profileApi = {
  getMyClientProfile: () => api.get<ClientProfile>('/clients/me').then((r) => r.data),
  updateMyClientProfile: (payload: Partial<ClientProfile>) =>
    api.put<ClientProfile>('/clients/me', payload).then((r) => r.data),
  listStaff: () => api.get<StaffProfile[]>('/staff').then((r) => r.data),
  listAccounts: () => api.get<AccountSummary[]>('/accounts').then((r) => r.data),
  createStaffAccount: (payload: {
    fullName: string;
    email: string;
    phone?: string;
    password: string;
    role: Role;
    jobTitle?: string;
    skillArea?: string;
  }) => api.post<AccountSummary>('/accounts', payload).then((r) => r.data),
  updateAccountRole: (accountId: number, role: Role, active: boolean) =>
    api.put<AccountSummary>(`/accounts/${accountId}/role`, { role, active }).then((r) => r.data),
};
