<script setup lang="ts">
import { usePrototypeStore } from '@/stores/prototype';
import StatusBadge from '@/components/ui/StatusBadge.vue';
import { BOOKING_LIFECYCLE } from '@/core/constants/studio';

const store = usePrototypeStore();

function advanceStatus(id: number) {
  const bk = store.bookings.find((b) => b.id === id);
  if (!bk) return;
  const idx = BOOKING_LIFECYCLE.indexOf(bk.status);
  if (idx >= 0 && idx < BOOKING_LIFECYCLE.length - 1) {
    bk.status = BOOKING_LIFECYCLE[idx + 1];
  }
}
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">STAFF / BOOKING OPERATIONS</div>
      <h1 class="mt-1 text-2xl font-bold">Active Bookings & Lifecycle</h1>
    </div>

    <div class="rounded-xl border border-[#f2c6c5] bg-[#FBEAE9] p-4 text-xs text-[#9E2A2B]">
      <strong>409 Conflict Guard (AT-06):</strong> Equipment <code>CAM-001 (Sony A7R V)</code> is already allocated to <code>BK-2026-104</code> for the selected window.
    </div>

    <div class="grid gap-4 md:grid-cols-2">
      <div v-for="bk in store.bookings" :key="bk.id" class="studio-card space-y-3">
        <div class="flex items-center justify-between">
          <div>
            <div class="font-bold">{{ bk.referenceCode }} — {{ bk.clientName }}</div>
            <div class="text-xs text-studio-muted">{{ bk.serviceType }} · {{ bk.eventDate }}</div>
          </div>
          <StatusBadge :status="bk.status" />
        </div>
        <div class="text-xs text-studio-muted">
          Agreed: LKR {{ bk.agreedAmount.toLocaleString() }} | Paid: LKR {{ bk.paidAmount.toLocaleString() }}
        </div>
        <button
          v-if="bk.status !== 'COMPLETED' && bk.status !== 'CANCELLED'"
          class="btn-studio-dark"
          @click="advanceStatus(bk.id)"
        >
          Advance Lifecycle →
        </button>
      </div>
    </div>
  </div>
</template>
