<script setup lang="ts">
import { BOOKING_LIFECYCLE, type BookingStatus } from '@/core/constants/studio';

defineProps<{ status: BookingStatus }>();
</script>

<template>
  <div class="studio-card">
    <div class="mb-4 text-[11px] font-bold tracking-[0.12em] text-studio-muted">BOOKING LIFECYCLE</div>
    <div v-if="status === 'CANCELLED'" class="rounded-lg bg-[#FBEAE9] p-3 text-xs font-semibold text-[#9E2A2B]">
      This booking has been CANCELLED.
    </div>
    <div v-else class="flex flex-wrap items-center justify-between gap-3">
      <div
        v-for="(step, idx) in BOOKING_LIFECYCLE"
        :key="step"
        class="flex flex-1 flex-col items-center text-center"
      >
        <div
          :class="[
            'mb-1.5 flex h-7 w-7 items-center justify-center rounded-full border text-xs font-bold',
            BOOKING_LIFECYCLE.indexOf(status) > idx
              ? 'border-studio-ink bg-studio-ink text-white'
              : BOOKING_LIFECYCLE.indexOf(status) === idx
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
</template>
