<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { operationsApi, type DeliveryDto } from '@/features/operations/api/operationsApi';
import StatusBadge from '@/components/ui/StatusBadge.vue';

const route = useRoute();
const bookingId = Number(route.params.bookingId);
const deliveries = ref<DeliveryDto[]>([]);
const errorMsg = ref('');
const signedInfo = ref('');

onMounted(async () => {
  try {
    deliveries.value = await operationsApi.listDeliveries(bookingId);
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Unable to load deliveries.';
  }
});

async function openAccess(deliveryId: number) {
  errorMsg.value = '';
  signedInfo.value = '';
  try {
    const res = await operationsApi.getDeliveryAccess(deliveryId);
    signedInfo.value = `Signed URL (expires ${res.expiresAt}): ${res.signedUrl}`;
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Access denied or link expired (403).';
  }
}
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">04 / PROTECTED MEDIA HANDOVER (AT-08)</div>
      <h1 class="mt-1 text-2xl font-bold">Delivered Media — Booking #{{ bookingId }}</h1>
    </div>

    <div v-if="errorMsg" class="rounded-lg bg-[#FBEAE9] p-3 text-xs text-[#9E2A2B]">{{ errorMsg }}</div>
    <div v-if="signedInfo" class="rounded-lg bg-[#E8F3EC] p-3 text-xs text-[#1E6B3A] break-all">{{ signedInfo }}</div>

    <div v-if="!deliveries.length" class="studio-card text-sm text-studio-muted">No media deliveries uploaded yet.</div>

    <div v-else class="grid gap-4 sm:grid-cols-2">
      <div v-for="d in deliveries" :key="d.deliveryId" class="studio-card space-y-3">
        <div class="flex items-center justify-between">
          <span class="font-semibold text-sm">Delivery #{{ d.deliveryId }}</span>
          <StatusBadge :status="d.deliveryStatus" />
        </div>
        <div class="text-xs text-studio-muted">Expires: {{ d.accessExpiresAt }}</div>
        <button class="btn-studio-dark" @click="openAccess(d.deliveryId)">Get Signed Download URL →</button>
      </div>
    </div>
  </div>
</template>
