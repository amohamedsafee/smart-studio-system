<script setup lang="ts">
import { usePrototypeStore } from '@/stores/prototype';
import StatusBadge from '@/components/ui/StatusBadge.vue';

const store = usePrototypeStore();
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">03 / BOOKING HISTORY</div>
      <h1 class="mt-1 text-2xl font-bold">My Bookings & Payment Progress</h1>
    </div>

    <div class="grid gap-4 md:grid-cols-2">
      <div v-for="bk in store.bookings" :key="bk.id" class="studio-card space-y-3">
        <div class="flex items-center justify-between">
          <span class="font-bold">{{ bk.referenceCode }}</span>
          <StatusBadge :status="bk.status" />
        </div>
        <div class="text-sm text-studio-muted">{{ bk.serviceType }} · {{ bk.eventDate }} · {{ bk.venue }}</div>
        <div class="rounded-lg bg-studio-stone p-3 text-xs">
          Agreed: <strong>LKR {{ bk.agreedAmount.toLocaleString() }}</strong> |
          Paid: <strong>LKR {{ bk.paidAmount.toLocaleString() }}</strong> |
          Outstanding: <strong>LKR {{ (bk.agreedAmount - bk.paidAmount).toLocaleString() }}</strong>
        </div>
      </div>
    </div>
  </div>
</template>
