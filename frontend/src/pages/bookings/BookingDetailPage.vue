<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { BOOKING_LIFECYCLE, type BookingStatus } from '@/core/constants/studio';
import { useAuthStore } from '@/stores/auth';
import { bookingApi, type BookingDto } from '@/features/bookings/api/bookingApi';
import { profileApi, type StaffProfile } from '@/features/auth/api/profileApi';
import {
  operationsApi,
  type AllocationDto,
  type CrewDto,
  type DeliveryDto,
  type EquipmentDto,
  type TaskDto,
} from '@/features/operations/api/operationsApi';
import StatusBadge from '@/components/ui/StatusBadge.vue';
import StatusTimeline from '@/components/ui/StatusTimeline.vue';
import StudioSelect from '@/components/ui/StudioSelect.vue';
import StudioDatePicker from '@/components/ui/StudioDatePicker.vue';

const route = useRoute();
const auth = useAuthStore();
const isStaff = computed(() => auth.isStaff);
const bookingId = Number(route.params.id);

const activeTab = ref<'overview' | 'crew' | 'equipment' | 'payments' | 'delivery' | 'review'>('overview');
const booking = ref<BookingDto | null>(null);
const staffList = ref<StaffProfile[]>([]);
const equipmentList = ref<EquipmentDto[]>([]);
const crewList = ref<CrewDto[]>([]);
const taskList = ref<TaskDto[]>([]);
const allocations = ref<AllocationDto[]>([]);
const deliveries = ref<DeliveryDto[]>([]);
const payments = ref<{
  agreedAmount: number;
  totalPaid: number;
  outstandingBalance: number;
  payments: Array<{ paymentId: number; amount: number; method: string; paymentStatus: string }>;
}>({ agreedAmount: 0, totalPaid: 0, outstandingBalance: 0, payments: [] });

// Forms
const crewStaffId = ref<number>(1);
const crewRole = ref('Lead Photographer');
const crewStart = ref('2027-03-10T09:00');
const crewEnd = ref('2027-03-10T13:00');

const taskName = ref('');
const taskPhase = ref<TaskDto['phase']>('PREPARATION');
const taskPriority = ref<TaskDto['priority']>('MEDIUM');
const taskAssigneeId = ref<number | undefined>(undefined);

const allocEquipmentId = ref<number>(1);
const allocStart = ref('2027-03-10T09:00');
const allocEnd = ref('2027-03-10T13:00');

const payAmount = ref(45000);
const payMethod = ref('BANK_TRANSFER');

const deliveryUrl = ref('https://cdn.studio99.lk/galleries/session');
const deliveryExpires = ref('2027-12-31T23:59');

const reviewRating = ref(5);
const reviewComments = ref('');

const feedbackMsg = ref('');
const errorMsg = ref('');

const staffOptions = computed(() =>
  staffList.value.map((s) => ({ label: `${s.fullName} (${s.role})`, value: s.staffId }))
);
const assigneeOptions = computed(() => [
  { label: 'Unassigned', value: undefined },
  ...staffList.value.map((s) => ({ label: s.fullName, value: s.staffId })),
]);
const phaseOptions = [
  { label: 'PREPARATION', value: 'PREPARATION' },
  { label: 'SHOOT', value: 'SHOOT' },
  { label: 'EDITING', value: 'EDITING' },
  { label: 'DELIVERY', value: 'DELIVERY' },
];
const priorityOptions = [
  { label: 'LOW', value: 'LOW' },
  { label: 'MEDIUM', value: 'MEDIUM' },
  { label: 'HIGH', value: 'HIGH' },
];
const equipmentOptions = computed(() =>
  equipmentList.value.map((eq) => ({ label: `${eq.assetCode} — ${eq.itemName}`, value: eq.equipmentId }))
);
const payMethodOptions = [
  { label: 'BANK_TRANSFER', value: 'BANK_TRANSFER' },
  { label: 'CASH', value: 'CASH' },
  { label: 'CARD', value: 'CARD' },
];
const ratingOptions = [
  { label: '★★★★★ (5 / 5)', value: 5 },
  { label: '★★★★☆ (4 / 5)', value: 4 },
  { label: '★★★☆☆ (3 / 5)', value: 3 },
];

onMounted(async () => {
  try {
    const [bk, pay, del] = await Promise.all([
      bookingApi.getBooking(bookingId),
      operationsApi.getPayments(bookingId),
      operationsApi.listDeliveries(bookingId),
    ]);
    booking.value = bk;
    payments.value = pay;
    payAmount.value = Math.max(0, pay.outstandingBalance);
    deliveries.value = del;

    if (isStaff.value) {
      const [staff, eq, crew, tasks, allocs] = await Promise.all([
        profileApi.listStaff(),
        operationsApi.listEquipment(),
        operationsApi.listCrew(bookingId),
        operationsApi.listTasks(bookingId),
        operationsApi.listBookingEquipment(bookingId),
      ]);
      staffList.value = staff;
      if (staff.length) crewStaffId.value = staff[0].staffId;
      equipmentList.value = eq;
      if (eq.length) allocEquipmentId.value = eq[0].equipmentId;
      crewList.value = crew;
      taskList.value = tasks;
      allocations.value = allocs;
    }
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Unable to load booking details.';
  }
});

async function advanceStatus() {
  if (!booking.value) return;
  const idx = BOOKING_LIFECYCLE.indexOf(booking.value.status);
  if (idx < 0 || idx >= BOOKING_LIFECYCLE.length - 1) return;
  errorMsg.value = '';
  try {
    booking.value = await bookingApi.transitionStatus(booking.value.bookingId, BOOKING_LIFECYCLE[idx + 1]);
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Status transition failed.';
  }
}

async function assignCrew() {
  errorMsg.value = '';
  feedbackMsg.value = '';
  try {
    const created = await operationsApi.assignCrew(bookingId, {
      staffId: crewStaffId.value,
      crewRole: crewRole.value,
      startAt: `${crewStart.value}:00`,
      endAt: `${crewEnd.value}:00`,
    });
    crewList.value.push(created);
    feedbackMsg.value = 'Crew assigned.';
  } catch (err: unknown) {
    const e = err as { response?: { status?: number; data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Failed to assign crew (possible 409 overlap).';
  }
}

async function addTask() {
  errorMsg.value = '';
  feedbackMsg.value = '';
  try {
    const created = await operationsApi.createTask(bookingId, {
      assignedStaffId: taskAssigneeId.value,
      taskName: taskName.value,
      phase: taskPhase.value,
      priority: taskPriority.value,
    });
    taskList.value.push(created);
    taskName.value = '';
    feedbackMsg.value = 'Task added.';
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Failed to create task.';
  }
}

async function allocateGear() {
  errorMsg.value = '';
  feedbackMsg.value = '';
  try {
    const created = await operationsApi.allocateEquipment(bookingId, {
      equipmentId: allocEquipmentId.value,
      issuedAt: `${allocStart.value}:00`,
      endAt: `${allocEnd.value}:00`,
    });
    allocations.value.push(created);
    feedbackMsg.value = `Allocated ${created.assetCode}.`;
  } catch (err: unknown) {
    const e = err as { response?: { status?: number; data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || '409 Conflict: Equipment already allocated for this period.';
  }
}

async function returnGear(allocationId: number) {
  errorMsg.value = '';
  try {
    const updated = await operationsApi.returnEquipment(allocationId, 'GOOD');
    const idx = allocations.value.findIndex((a) => a.allocationId === allocationId);
    if (idx >= 0) allocations.value[idx] = updated;
    feedbackMsg.value = 'Equipment marked returned.';
  } catch {
    errorMsg.value = 'Failed to return equipment.';
  }
}

async function recordPayment() {
  errorMsg.value = '';
  feedbackMsg.value = '';
  try {
    await operationsApi.recordPayment(bookingId, { amount: payAmount.value, method: payMethod.value });
    payments.value = await operationsApi.getPayments(bookingId);
    payAmount.value = Math.max(0, payments.value.outstandingBalance);
    feedbackMsg.value = 'Payment recorded.';
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Failed to record payment.';
  }
}

async function uploadDelivery() {
  errorMsg.value = '';
  feedbackMsg.value = '';
  try {
    const created = await operationsApi.createDelivery(bookingId, {
      storageUrl: deliveryUrl.value,
      accessExpiresAt: `${deliveryExpires.value}:00`,
    });
    deliveries.value.push(created);
    feedbackMsg.value = 'Media delivery published & client notified.';
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Failed to create delivery.';
  }
}

async function openSignedAccess(deliveryId: number) {
  errorMsg.value = '';
  try {
    const res = await operationsApi.getDeliveryAccess(deliveryId);
    feedbackMsg.value = `Signed URL (expires ${res.expiresAt}): ${res.signedUrl}`;
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Access denied or link expired (403).';
  }
}

async function submitReview() {
  errorMsg.value = '';
  feedbackMsg.value = '';
  try {
    await operationsApi.submitReview(bookingId, { rating: reviewRating.value, comments: reviewComments.value });
    feedbackMsg.value = 'Thank you for your review!';
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Could not submit review.';
  }
}
</script>

<template>
  <div v-if="booking" class="space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <div>
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">BOOKING DETAIL</div>
        <h1 class="mt-1 text-2xl font-bold">{{ booking.referenceCode }} — {{ booking.serviceTypeTitle }}</h1>
      </div>
      <div class="flex items-center gap-3">
        <StatusBadge :status="booking.status" />
        <button
          v-if="isStaff && booking.status !== 'COMPLETED' && booking.status !== 'CANCELLED'"
          class="btn-studio-dark"
          @click="advanceStatus"
        >
          Advance Lifecycle →
        </button>
      </div>
    </div>

    <StatusTimeline :status="booking.status" />

    <div class="flex flex-wrap gap-2">
      <button
        v-for="t in (isStaff ? ['overview', 'crew', 'equipment', 'payments', 'delivery'] : ['overview', 'payments', 'delivery', 'review'])"
        :key="t"
        :class="['rounded-full border px-4 py-1.5 text-xs font-semibold uppercase', activeTab === t ? 'border-studio-ink bg-studio-ink text-white' : 'border-studio-border bg-white']"
        @click="activeTab = t as typeof activeTab"
      >
        {{ t }}
      </button>
    </div>

    <div v-if="feedbackMsg" class="rounded-lg bg-[#E8F3EC] p-3 text-xs font-semibold text-[#1E6B3A] break-all">{{ feedbackMsg }}</div>
    <div v-if="errorMsg" class="rounded-lg bg-[#FBEAE9] p-3 text-xs font-semibold text-[#9E2A2B]">{{ errorMsg }}</div>

    <!-- OVERVIEW -->
    <div v-if="activeTab === 'overview'" class="grid gap-4 md:grid-cols-2">
      <div class="studio-card space-y-2 text-sm">
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">EVENT SUMMARY</div>
        <div><strong>Client:</strong> {{ booking.clientName }}</div>
        <div><strong>Event Date:</strong> {{ booking.eventDate }}</div>
        <div><strong>Venue:</strong> {{ booking.venue }}</div>
        <div><strong>Originating Enquiry:</strong> {{ booking.enquiryReferenceCode }}</div>
      </div>
      <div class="studio-card space-y-2 text-sm">
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">BALANCE SUMMARY (AT-07)</div>
        <div>Agreed: <strong>LKR {{ payments.agreedAmount.toLocaleString() }}</strong></div>
        <div>Paid: <strong>LKR {{ payments.totalPaid.toLocaleString() }}</strong></div>
        <div>Outstanding: <strong class="text-[#9A6312]">LKR {{ payments.outstandingBalance.toLocaleString() }}</strong></div>
      </div>
    </div>

    <!-- CREW & TASKS -->
    <div v-if="activeTab === 'crew'" class="grid gap-6 md:grid-cols-2">
      <div class="studio-card space-y-4">
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">CREW ASSIGNMENT (409 OVERLAP GUARD)</div>
        <div v-for="c in crewList" :key="c.crewId" class="flex justify-between border-b border-studio-border/60 py-2 text-xs">
          <span><strong>{{ c.staffName }}</strong> ({{ c.crewRole }})</span>
          <span class="text-studio-muted">{{ c.startAt }}</span>
        </div>
        <form class="space-y-2 pt-2" @submit.prevent="assignCrew">
          <StudioSelect v-model="crewStaffId" :options="staffOptions" size="sm" />
          <input v-model="crewRole" required placeholder="Crew Role" class="w-full rounded-lg border border-studio-border px-2.5 py-1.5 text-xs" />
          <div class="grid grid-cols-2 gap-2">
            <StudioDatePicker v-model="crewStart" mode="datetime" size="sm" />
            <StudioDatePicker v-model="crewEnd" mode="datetime" size="sm" />
          </div>
          <button type="submit" class="btn-studio-dark">+ ASSIGN CREW</button>
        </form>
      </div>

      <div class="studio-card space-y-4">
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">PRODUCTION CHECKLIST</div>
        <div v-for="t in taskList" :key="t.taskId" class="flex justify-between border-b border-studio-border/60 py-2 text-xs">
          <span>[{{ t.phase }}] {{ t.taskName }}</span>
          <StatusBadge :status="t.status" />
        </div>
        <form class="space-y-2 pt-2" @submit.prevent="addTask">
          <input v-model="taskName" required placeholder="Task description" class="w-full rounded-lg border border-studio-border px-2.5 py-1.5 text-xs" />
          <div class="grid grid-cols-3 gap-2">
            <StudioSelect v-model="taskPhase" :options="phaseOptions" size="sm" />
            <StudioSelect v-model="taskPriority" :options="priorityOptions" size="sm" />
            <StudioSelect v-model="taskAssigneeId" :options="assigneeOptions" size="sm" />
          </div>
          <button type="submit" class="btn-studio-dark">+ ADD TASK</button>
        </form>
      </div>
    </div>

    <!-- EQUIPMENT -->
    <div v-if="activeTab === 'equipment'" class="grid gap-6 md:grid-cols-2">
      <div class="studio-card space-y-3">
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">ALLOCATED EQUIPMENT</div>
        <div v-for="a in allocations" :key="a.allocationId" class="flex items-center justify-between border-b border-studio-border/60 py-2 text-xs">
          <span><strong>{{ a.assetCode }}</strong> — {{ a.itemName }}</span>
          <button class="btn-studio-outline" @click="returnGear(a.allocationId)">Mark Returned</button>
        </div>
      </div>
      <form class="studio-card space-y-3" @submit.prevent="allocateGear">
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">ALLOCATE EQUIPMENT (AT-06)</div>
        <StudioSelect v-model="allocEquipmentId" :options="equipmentOptions" size="sm" />
        <div class="grid grid-cols-2 gap-2">
          <StudioDatePicker v-model="allocStart" mode="datetime" size="sm" />
          <StudioDatePicker v-model="allocEnd" mode="datetime" size="sm" />
        </div>
        <button type="submit" class="btn-studio-dark">+ ALLOCATE ITEM</button>
      </form>
    </div>

    <!-- PAYMENTS -->
    <div v-if="activeTab === 'payments'" class="grid gap-4 md:grid-cols-2">
      <div class="studio-card space-y-3">
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">PAYMENT LEDGER</div>
        <div v-for="p in payments.payments" :key="p.paymentId" class="flex justify-between border-b border-studio-border/60 py-2 text-sm">
          <span>{{ p.method }} — LKR {{ p.amount.toLocaleString() }}</span>
          <StatusBadge :status="p.paymentStatus" />
        </div>
      </div>
      <form v-if="isStaff" class="studio-card space-y-3" @submit.prevent="recordPayment">
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">RECORD PAYMENT</div>
        <input v-model.number="payAmount" type="number" min="1" class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
        <StudioSelect v-model="payMethod" :options="payMethodOptions" />
        <button type="submit" class="btn-studio-dark">RECORD PAYMENT →</button>
      </form>
    </div>

    <!-- DELIVERY -->
    <div v-if="activeTab === 'delivery'" class="grid gap-6 md:grid-cols-2">
      <div class="studio-card space-y-3">
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">DELIVERIES (AT-08)</div>
        <div v-for="d in deliveries" :key="d.deliveryId" class="flex items-center justify-between border-b border-studio-border/60 py-2 text-xs">
          <span>Delivery #{{ d.deliveryId }} (exp {{ d.accessExpiresAt }})</span>
          <button class="btn-studio-outline" @click="openSignedAccess(d.deliveryId)">Get Signed URL</button>
        </div>
      </div>
      <form v-if="isStaff" class="studio-card space-y-3" @submit.prevent="uploadDelivery">
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">PUBLISH MEDIA DELIVERY</div>
        <input v-model="deliveryUrl" required placeholder="S3 / Cloudinary Gallery URL" class="w-full rounded-lg border border-studio-border px-3 py-2 text-xs" />
        <StudioDatePicker v-model="deliveryExpires" mode="datetime" size="sm" />
        <button type="submit" class="btn-studio-dark">PUBLISH DELIVERY →</button>
      </form>
    </div>

    <!-- REVIEW -->
    <form v-if="activeTab === 'review'" class="studio-card max-w-md space-y-3" @submit.prevent="submitReview">
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">CLIENT FEEDBACK (AT-09)</div>
      <StudioSelect v-model="reviewRating" :options="ratingOptions" />
      <textarea v-model="reviewComments" rows="3" placeholder="Share your experience with STUDIO 99..." class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
      <button type="submit" class="btn-studio-dark">SUBMIT REVIEW →</button>
    </form>
  </div>
</template>
