<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { operationsApi } from '@/features/operations/api/operationsApi';

const summary = ref({
  totalEnquiries: 18,
  totalBookings: 14,
  completedBookings: 6,
  totalEquipment: 12,
  totalAgreedAmount: 1420000,
  totalCollectedRevenue: 1110000,
  totalOutstandingBalance: 310000,
});

const auditLogs = ref<Array<{ auditId: number; actorEmail: string; entityName: string; action: string; oldValue: string; newValue: string }>>([
  { auditId: 1, actorEmail: 'admin@smartstudio.local', entityName: 'BOOKING', action: 'STATUS_CHANGE', oldValue: 'CONFIRMED', newValue: 'PRODUCTION' },
  { auditId: 2, actorEmail: 'accountant@studio99.lk', entityName: 'PAYMENT', action: 'RECORD_PAYMENT', oldValue: '-', newValue: '45000 (PAID)' },
]);

onMounted(async () => {
  try {
    summary.value = await operationsApi.getReportSummary();
    auditLogs.value = await operationsApi.getAuditLogs();
  } catch {
    // Prototype fallback
  }
});
</script>

<template>
  <div class="space-y-6">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">ADMIN / REPORTS & AUDIT LOGS</div>
      <h1 class="mt-1 text-2xl font-bold">STUDIO 99 Executive Overview</h1>
    </div>

    <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
      <div class="studio-card"><div class="text-[11px] font-bold text-studio-muted">COLLECTED REVENUE</div><div class="mt-2 text-2xl font-bold">LKR {{ summary.totalCollectedRevenue.toLocaleString() }}</div></div>
      <div class="studio-card"><div class="text-[11px] font-bold text-studio-muted">OUTSTANDING</div><div class="mt-2 text-2xl font-bold">LKR {{ summary.totalOutstandingBalance.toLocaleString() }}</div></div>
      <div class="studio-card"><div class="text-[11px] font-bold text-studio-muted">TOTAL BOOKINGS</div><div class="mt-2 text-2xl font-bold">{{ summary.totalBookings }}</div></div>
      <div class="studio-card"><div class="text-[11px] font-bold text-studio-muted">COMPLETED</div><div class="mt-2 text-2xl font-bold">{{ summary.completedBookings }}</div></div>
    </div>

    <div class="studio-card overflow-x-auto">
      <div class="mb-3 text-[11px] font-bold tracking-[0.12em] text-studio-muted">AUDIT TRAIL</div>
      <table class="w-full text-left text-sm">
        <thead>
          <tr class="border-b border-studio-border text-[11px] uppercase tracking-wider text-studio-muted">
            <th class="py-2">Actor</th>
            <th class="py-2">Entity</th>
            <th class="py-2">Action</th>
            <th class="py-2">Change</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="log in auditLogs" :key="log.auditId" class="border-b border-studio-border/60">
            <td class="py-2.5 text-xs">{{ log.actorEmail }}</td>
            <td class="py-2.5 font-semibold">{{ log.entityName }}</td>
            <td class="py-2.5 text-xs">{{ log.action }}</td>
            <td class="py-2.5 text-xs text-studio-muted">{{ log.oldValue }} → {{ log.newValue }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
