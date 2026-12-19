<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { bookingApi, type BookingDto } from '@/features/bookings/api/bookingApi';
import StatusBadge from '@/components/ui/StatusBadge.vue';

const bookings = ref<BookingDto[]>([]);
const loading = ref(true);

onMounted(async () => {
  try {
    bookings.value = await bookingApi.listBookings();
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">03 / BOOKING HISTORY</div>
      <h1 class="mt-1 text-2xl font-bold">My Bookings & Payment Progress</h1>
    </div>

    <div v-if="loading" class="studio-card text-sm text-studio-muted">Loading bookings...</div>
    <div v-else-if="!bookings.length" class="studio-card text-sm text-studio-muted">No confirmed bookings yet.</div>

    <div v-else class="grid gap-4 md:grid-cols-2">
      <div v-for="bk in bookings" :key="bk.bookingId" class="studio-card space-y-3">
        <div class="flex items-center justify-between">
          <RouterLink :to="`/client/bookings/${bk.bookingId}`" class="font-bold underline-offset-4 hover:underline">
            {{ bk.referenceCode }}
          </RouterLink>
          <StatusBadge :status="bk.status" />
        </div>
        <div class="text-sm text-studio-muted">{{ bk.serviceTypeTitle }} · {{ bk.eventDate }} · {{ bk.venue }}</div>
        <div class="rounded-lg bg-studio-stone p-3 text-xs">
          Agreed Amount: <strong>LKR {{ bk.agreedAmount.toLocaleString() }}</strong>
        </div>
        <RouterLink :to="`/client/bookings/${bk.bookingId}`" class="btn-studio-outline">View Details →</RouterLink>
      </div>
    </div>
  </div>
</template>
