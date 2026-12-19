import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import type { BookingStatus, EnquiryStatus, Role, TaskStatus } from '@/core/constants/studio';

export interface EnquiryItem {
  id: number;
  referenceCode: string;
  clientName: string;
  serviceType: string;
  eventDate: string;
  venue: string;
  source: string;
  status: EnquiryStatus;
  appointmentTime?: string;
  appointmentStatus?: 'REQUESTED' | 'APPROVED' | 'RESCHEDULE_SUGGESTED' | 'REJECTED';
}

export interface BookingItem {
  id: number;
  referenceCode: string;
  clientName: string;
  serviceType: string;
  eventDate: string;
  venue: string;
  agreedAmount: number;
  paidAmount: number;
  status: BookingStatus;
  deliveryExpiresAt?: string;
  reviewRating?: number;
  reviewComment?: string;
}

export interface TaskItem {
  id: number;
  bookingRef: string;
  taskName: string;
  phase: 'PREPARATION' | 'SHOOT' | 'EDITING' | 'DELIVERY';
  assignee: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH';
  status: TaskStatus;
}

export const usePrototypeStore = defineStore('prototype', () => {
  const activeRole = ref<Role>('CLIENT');

  const enquiries = ref<EnquiryItem[]>([
    {
      id: 1,
      referenceCode: 'ENQ-2026-041',
      clientName: 'Santhosh B.',
      serviceType: 'Fashion Shoot',
      eventDate: '2027-01-24',
      venue: 'CHĒ Studio Colombo',
      source: 'Website',
      status: 'CONSULTATION',
      appointmentTime: '22 Dec, 2:00 PM',
      appointmentStatus: 'RESCHEDULE_SUGGESTED',
    },
    {
      id: 2,
      referenceCode: 'ENQ-2026-042',
      clientName: 'Amaya Perera',
      serviceType: 'Individual Portraits',
      eventDate: '2027-02-02',
      venue: 'CHĒ Studio Colombo',
      source: 'Instagram',
      status: 'NEW',
    },
    {
      id: 3,
      referenceCode: 'ENQ-2026-040',
      clientName: 'Kasun Mendis',
      serviceType: 'Corporate Portraits',
      eventDate: '2027-01-12',
      venue: 'Colombo 03',
      source: 'Referral',
      status: 'ACCEPTED',
    },
  ]);

  const bookings = ref<BookingItem[]>([
    {
      id: 108,
      referenceCode: 'BK-2026-108',
      clientName: 'Santhosh B.',
      serviceType: 'Couple Portraits',
      eventDate: '2027-01-18',
      venue: 'CHĒ Studio Colombo',
      agreedAmount: 90000,
      paidAmount: 45000,
      status: 'EDITING',
    },
    {
      id: 94,
      referenceCode: 'BK-2026-094',
      clientName: 'Santhosh B.',
      serviceType: 'Individual Portraits',
      eventDate: '2026-11-28',
      venue: 'CHĒ Studio Colombo',
      agreedAmount: 30000,
      paidAmount: 30000,
      status: 'COMPLETED',
      deliveryExpiresAt: '14 days remaining',
    },
  ]);

  const tasks = ref<TaskItem[]>([
    {
      id: 1,
      bookingRef: 'BK-2026-108',
      taskName: 'Prep studio backdrop & Profoto lighting kit',
      phase: 'PREPARATION',
      assignee: 'Ruwan S.',
      priority: 'HIGH',
      status: 'DONE',
    },
    {
      id: 2,
      bookingRef: 'BK-2026-108',
      taskName: 'Shoot couple portrait session (Studio A)',
      phase: 'SHOOT',
      assignee: 'Nadeesha K.',
      priority: 'HIGH',
      status: 'IN_PROGRESS',
    },
    {
      id: 3,
      bookingRef: 'BK-2026-108',
      taskName: 'Color grade 40 selected frames',
      phase: 'EDITING',
      assignee: 'Kavindi R.',
      priority: 'MEDIUM',
      status: 'TODO',
    },
  ]);

  const equipment = ref([
    { id: 1, assetCode: 'CAM-001', itemName: 'Sony A7R V Body', category: 'camera', condition: 'GOOD', availability: 'Allocated (BK-104)' },
    { id: 2, assetCode: 'LENS-004', itemName: 'Sony 85mm f/1.4 GM', category: 'lens', condition: 'GOOD', availability: 'Available' },
    { id: 3, assetCode: 'LGT-003', itemName: 'Godox AD600 Pro', category: 'lighting', condition: 'NEEDS_REPAIR', availability: 'Maintenance' },
  ]);

  const isStaff = computed(() => activeRole.value !== 'CLIENT');

  function addEnquiry(payload: { serviceType: string; eventDate: string; venue: string }) {
    const nextNum = 43 + enquiries.value.length;
    const item: EnquiryItem = {
      id: Date.now(),
      referenceCode: `ENQ-2026-0${nextNum}`,
      clientName: 'Santhosh B.',
      serviceType: payload.serviceType,
      eventDate: payload.eventDate,
      venue: payload.venue,
      source: 'Client Portal',
      status: 'NEW',
    };
    enquiries.value.unshift(item);
    return item;
  }

  function convertEnquiry(enquiryId: number, agreedAmount: number) {
    const enq = enquiries.value.find((e) => e.id === enquiryId);
    if (!enq) return;
    enq.status = 'ACCEPTED';
    const nextBk = 109 + bookings.value.length;
    bookings.value.unshift({
      id: nextBk,
      referenceCode: `BK-2026-${nextBk}`,
      clientName: enq.clientName,
      serviceType: enq.serviceType,
      eventDate: enq.eventDate,
      venue: enq.venue,
      agreedAmount,
      paidAmount: 0,
      status: 'CONFIRMED',
    });
  }

  function cycleTaskStatus(taskId: number) {
    const task = tasks.value.find((t) => t.id === taskId);
    if (!task) return;
    const order: TaskStatus[] = ['TODO', 'IN_PROGRESS', 'DONE'];
    task.status = order[(order.indexOf(task.status) + 1) % order.length];
  }

  return {
    activeRole,
    isStaff,
    enquiries,
    bookings,
    tasks,
    equipment,
    addEnquiry,
    convertEnquiry,
    cycleTaskStatus,
  };
});
