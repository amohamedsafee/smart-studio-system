<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { enquiryApi, type EnquiryDto } from '@/features/enquiries/api/enquiryApi';
import { bookingApi, type BookingDto } from '@/features/bookings/api/bookingApi';
import { operationsApi } from '@/features/operations/api/operationsApi';
import StatusBadge from '@/components/ui/StatusBadge.vue';
import StatusTimeline from '@/components/ui/StatusTimeline.vue';

const auth = useAuthStore();
const enquiries = ref<EnquiryDto[]>([]);
const bookings = ref<BookingDto[]>([]);
const outstandingBalance = ref<number | null>(null);
const loading = ref(true);

onMounted(async () => {
  try {
    const [enqData, bkData] = await Promise.all([
      enquiryApi.listEnquiries(),
      bookingApi.listBookings(),
    ]);
    enquiries.value = enqData;
    bookings.value = bkData;
    if (bkData.length > 0) {
      const pay = await operationsApi.getPayments(bkData[0].bookingId);
      outstandingBalance.value = pay.outstandingBalance;
    }
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div class="space-y-6">
    <div class="flex flex-wrap items-end justify-between gap-4">
      <div>
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">01 / CLIENT PORTAL OVERVIEW</div>
        <h1 class="mt-1 text-2xl font-bold">Welcome back, {{ auth.user?.fullName }}</h1>
      </div>
      <StatusBadge :status="auth.user?.role || 'CLIENT'" />
    </div>

    <div v-if="loading" class="studio-card text-sm text-studio-muted">Loading your studio overview...</div>

    <template v-else>
      <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div class="studio-card">
          <div class="text-[11px] font-bold tracking-wider text-studio-muted">MY ENQUIRIES</div>
          <div class="mt-2 text-2xl font-bold">{{ enquiries.length }}</div>
        </div>
        <div class="studio-card">
          <div class="text-[11px] font-bold tracking-wider text-studio-muted">NEXT BOOKING</div>
          <div class="mt-2 text-2xl font-bold">{{ bookings[0]?.eventDate || 'None' }}</div>
          <div class="text-xs text-studio-muted">{{ bookings[0]?.serviceTypeTitle || 'Submit an enquiry to start' }}</div>
        </div>
        <div class="studio-card">
          <div class="text-[11px] font-bold tracking-wider text-studio-muted">BALANCE DUE</div>
          <div class="mt-2 text-2xl font-bold">
            {{ outstandingBalance !== null ? `LKR ${outstandingBalance.toLocaleString()}` : '—' }}
          </div>
        </div>
        <div class="studio-card">
          <div class="text-[11px] font-bold tracking-wider text-studio-muted">TOTAL BOOKINGS</div>
          <div class="mt-2 text-2xl font-bold">{{ bookings.length }}</div>
        </div>
      </div>

      <StatusTimeline v-if="bookings.length" :status="bookings[0].status" />

      <div class="studio-card">
        <div class="mb-3 flex items-center justify-between">
          <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">RECENT ENQUIRIES</div>
          <RouterLink to="/client/enquiries" class="text-xs font-semibold underline">View all</RouterLink>
        </div>
        <div v-if="!enquiries.length" class="text-sm text-studio-muted">No enquiries yet.</div>
        <div v-else class="overflow-x-auto">
          <table class="w-full text-left text-sm">
            <thead>
              <tr class="border-b border-studio-border text-[11px] uppercase tracking-wider text-studio-muted">
                <th class="py-2">Ref</th>
                <th class="py-2">Service</th>
                <th class="py-2">Event Date</th>
                <th class="py-2">Status</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="enq in enquiries.slice(0, 5)" :key="enq.enquiryId" class="border-b border-studio-border/60">
                <td class="py-2.5 font-semibold">{{ enq.referenceCode }}</td>
                <td class="py-2.5">{{ enq.serviceTypeTitle }}</td>
                <td class="py-2.5">{{ enq.eventDate }}</td>
                <td class="py-2.5"><StatusBadge :status="enq.status" /></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </template>
  </div>
</template>
