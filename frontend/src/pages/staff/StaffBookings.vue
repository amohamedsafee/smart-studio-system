<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { BOOKING_LIFECYCLE, type BookingStatus } from '@/core/constants/studio';
import { bookingApi, type BookingDto } from '@/features/bookings/api/bookingApi';
import StatusBadge from '@/components/ui/StatusBadge.vue';

const bookings = ref<BookingDto[]>([]);
const loading = ref(true);
const errorMsg = ref('');

onMounted(async () => {
  try {
    bookings.value = await bookingApi.listBookings();
  } catch {
    errorMsg.value = 'Failed to load bookings.';
  } finally {
    loading.value = false;
  }
});

async function advanceStatus(bk: BookingDto) {
  const idx = BOOKING_LIFECYCLE.indexOf(bk.status);
  if (idx < 0 || idx >= BOOKING_LIFECYCLE.length - 1) return;
  const nextStatus: BookingStatus = BOOKING_LIFECYCLE[idx + 1];
  errorMsg.value = '';
  try {
    const updated = await bookingApi.transitionStatus(bk.bookingId, nextStatus);
    const pos = bookings.value.findIndex((b) => b.bookingId === bk.bookingId);
    if (pos >= 0) bookings.value[pos] = updated;
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Status transition failed.';
  }
}
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">STAFF / BOOKING OPERATIONS</div>
      <h1 class="mt-1 text-2xl font-bold">Active Bookings & Lifecycle</h1>
    </div>

    <div v-if="errorMsg" class="rounded-lg bg-[#FBEAE9] p-3 text-xs text-[#9E2A2B]">{{ errorMsg }}</div>
    <div v-if="loading" class="studio-card text-sm text-studio-muted">Loading bookings...</div>
    <div v-else-if="!bookings.length" class="studio-card text-sm text-studio-muted">No bookings found.</div>

    <div v-else class="grid gap-4 md:grid-cols-2">
      <div v-for="bk in bookings" :key="bk.bookingId" class="studio-card space-y-3">
        <div class="flex items-center justify-between">
          <div>
            <RouterLink :to="`/staff/bookings/${bk.bookingId}`" class="font-bold underline-offset-4 hover:underline">
              {{ bk.referenceCode }} — {{ bk.clientName }}
            </RouterLink>
            <div class="text-xs text-studio-muted">{{ bk.serviceTypeTitle }} · {{ bk.eventDate }}</div>
          </div>
          <StatusBadge :status="bk.status" />
        </div>
        <div class="text-xs text-studio-muted">Agreed: LKR {{ bk.agreedAmount.toLocaleString() }} · {{ bk.venue }}</div>
        <div class="flex flex-wrap gap-2">
          <button
            v-if="bk.status !== 'COMPLETED' && bk.status !== 'CANCELLED'"
            class="btn-studio-dark"
            @click="advanceStatus(bk)"
          >
            Advance Lifecycle →
          </button>
          <RouterLink :to="`/staff/bookings/${bk.bookingId}`" class="btn-studio-outline">Open Operations</RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>
