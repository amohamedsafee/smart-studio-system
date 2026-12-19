<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{ status: string }>();

const badgeClass = computed(() => {
  const s = props.status.toUpperCase();
  if (['CONFIRMED', 'APPROVED', 'PAID', 'DONE', 'GOOD', 'COMPLETED', 'ACCEPTED'].includes(s)) {
    return 'bg-[#E8F3EC] text-[#1E6B3A]';
  }
  if (['CONSULTATION', 'IN_PROGRESS', 'RESCHEDULE_SUGGESTED', 'NEEDS_REPAIR', 'MEDIUM'].includes(s)) {
    return 'bg-[#FDF4E3] text-[#9A6312]';
  }
  if (['CANCELLED', 'REJECTED', 'EXPIRED', 'HIGH', 'DAMAGED'].includes(s)) {
    return 'bg-[#FBEAE9] text-[#9E2A2B]';
  }
  return 'bg-[#EBF2FA] text-[#1F558C]';
});
</script>

<template>
  <span :class="['inline-block rounded-full px-2.5 py-0.5 text-[11px] font-semibold tracking-wide', badgeClass]">
    {{ status }}
  </span>
</template>
