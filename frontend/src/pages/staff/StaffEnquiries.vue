<script setup lang="ts">
import { ref } from 'vue';
import { usePrototypeStore } from '@/stores/prototype';
import StatusBadge from '@/components/ui/StatusBadge.vue';

const store = usePrototypeStore();
const filter = ref('ALL');
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">STAFF / ENQUIRY INBOX</div>
      <h1 class="mt-1 text-2xl font-bold">Enquiries & Consultations</h1>
    </div>

    <div class="flex flex-wrap gap-2">
      <button
        v-for="tab in ['ALL', 'NEW', 'CONSULTATION', 'ACCEPTED']"
        :key="tab"
        :class="['rounded-full border px-3.5 py-1 text-xs font-semibold', filter === tab ? 'border-studio-ink bg-studio-ink text-white' : 'border-studio-border bg-white']"
        @click="filter = tab"
      >
        {{ tab }}
      </button>
    </div>

    <div class="studio-card overflow-x-auto">
      <table class="w-full text-left text-sm">
        <thead>
          <tr class="border-b border-studio-border text-[11px] uppercase tracking-wider text-studio-muted">
            <th class="py-2">Ref</th>
            <th class="py-2">Client</th>
            <th class="py-2">Service</th>
            <th class="py-2">Event Date</th>
            <th class="py-2">Status</th>
            <th class="py-2">Action</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="enq in store.enquiries.filter((e) => filter === 'ALL' || e.status === filter)"
            :key="enq.id"
            class="border-b border-studio-border/60"
          >
            <td class="py-3 font-semibold">{{ enq.referenceCode }}</td>
            <td class="py-3">{{ enq.clientName }}</td>
            <td class="py-3">{{ enq.serviceType }}</td>
            <td class="py-3">{{ enq.eventDate }}</td>
            <td class="py-3"><StatusBadge :status="enq.status" /></td>
            <td class="py-3">
              <button
                v-if="enq.status !== 'ACCEPTED'"
                class="btn-studio-outline"
                @click="store.convertEnquiry(enq.id, 45000)"
              >
                Convert to Booking →
              </button>
              <span v-else class="text-xs text-studio-muted">Converted</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
