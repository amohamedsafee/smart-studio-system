<script setup lang="ts">
import { usePrototypeStore } from '@/stores/prototype';
import StatusBadge from '@/components/ui/StatusBadge.vue';
import { BOOKING_LIFECYCLE } from '@/core/constants/studio';

const store = usePrototypeStore();
const activeBooking = store.bookings[0];
</script>

<template>
  <div class="space-y-6">
    <div class="flex flex-wrap items-end justify-between gap-4">
      <div>
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">01 / CLIENT PORTAL OVERVIEW</div>
        <h1 class="mt-1 text-2xl font-bold">Welcome back, Santhosh</h1>
      </div>
      <StatusBadge :status="store.activeRole" />
    </div>

    <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
      <div class="studio-card">
        <div class="text-[11px] font-bold tracking-wider text-studio-muted">ACTIVE ENQUIRIES</div>
        <div class="mt-2 text-2xl font-bold">{{ store.enquiries.length }}</div>
      </div>
      <div class="studio-card">
        <div class="text-[11px] font-bold tracking-wider text-studio-muted">UPCOMING SHOOT</div>
        <div class="mt-2 text-2xl font-bold">{{ activeBooking.eventDate }}</div>
        <div class="text-xs text-studio-muted">{{ activeBooking.serviceType }}</div>
      </div>
      <div class="studio-card">
        <div class="text-[11px] font-bold tracking-wider text-studio-muted">BALANCE DUE</div>
        <div class="mt-2 text-2xl font-bold">LKR {{ (activeBooking.agreedAmount - activeBooking.paidAmount).toLocaleString() }}</div>
      </div>
      <div class="studio-card">
        <div class="text-[11px] font-bold tracking-wider text-studio-muted">DELIVERED GALLERY</div>
        <div class="mt-2 text-2xl font-bold">1 Ready</div>
        <div class="text-xs text-[#1E6B3A]">Expires in 14 days</div>
      </div>
    </div>

    <div class="studio-card">
      <div class="mb-4 text-[11px] font-bold tracking-[0.12em] text-studio-muted">
        BOOKING LIFECYCLE — {{ activeBooking.referenceCode }} ({{ activeBooking.serviceType }})
      </div>
      <div class="flex flex-wrap items-center justify-between gap-3">
        <div
          v-for="(step, idx) in BOOKING_LIFECYCLE"
          :key="step"
          class="flex flex-1 flex-col items-center text-center"
        >
          <div
            :class="[
              'mb-1.5 flex h-7 w-7 items-center justify-center rounded-full border text-xs font-bold',
              BOOKING_LIFECYCLE.indexOf(activeBooking.status) > idx
                ? 'border-studio-ink bg-studio-ink text-white'
                : BOOKING_LIFECYCLE.indexOf(activeBooking.status) === idx
                ? 'border-[#9A6312] bg-[#FDF4E3] text-[#9A6312]'
                : 'border-studio-border bg-white text-studio-muted',
            ]"
          >
            {{ idx + 1 }}
          </div>
          <span class="text-[11px] font-semibold">{{ step }}</span>
        </div>
      </div>
    </div>

    <div class="studio-card">
      <div class="mb-3 text-[11px] font-bold tracking-[0.12em] text-studio-muted">MY ENQUIRIES</div>
      <div class="overflow-x-auto">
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
            <tr v-for="enq in store.enquiries" :key="enq.id" class="border-b border-studio-border/60">
              <td class="py-2.5 font-semibold">{{ enq.referenceCode }}</td>
              <td class="py-2.5">{{ enq.serviceType }}</td>
              <td class="py-2.5">{{ enq.eventDate }}</td>
              <td class="py-2.5"><StatusBadge :status="enq.status" /></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>
