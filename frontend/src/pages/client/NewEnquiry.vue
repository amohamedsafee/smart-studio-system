<script setup lang="ts">
import { ref } from 'vue';
import { usePrototypeStore } from '@/stores/prototype';

const store = usePrototypeStore();
const serviceType = ref('Couple Portraits');
const eventDate = ref('2027-02-14');
const venue = ref('CHĒ Studio Colombo');
const submittedRef = ref('');

function submitEnquiry() {
  const created = store.addEnquiry({
    serviceType: serviceType.value,
    eventDate: eventDate.value,
    venue: venue.value,
  });
  submittedRef.value = created.referenceCode;
}
</script>

<template>
  <div class="max-w-xl space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">02 / NEW ENQUIRY</div>
      <h1 class="mt-1 text-2xl font-bold">Book a Session</h1>
    </div>

    <div v-if="submittedRef" class="rounded-xl border border-[#1E6B3A]/30 bg-[#E8F3EC] p-4 text-sm text-[#1E6B3A]">
      Enquiry submitted! Reference code: <strong>{{ submittedRef }}</strong>
    </div>

    <form class="studio-card space-y-4" @submit.prevent="submitEnquiry">
      <div>
        <label class="mb-1 block text-xs font-semibold">Service Type</label>
        <select v-model="serviceType" class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm">
          <option>Individual Portraits</option>
          <option>Couple Portraits</option>
          <option>Family / Group Portraits</option>
          <option>Fashion Shoot</option>
        </select>
      </div>
      <div class="grid gap-4 sm:grid-cols-2">
        <div>
          <label class="mb-1 block text-xs font-semibold">Preferred Event Date</label>
          <input v-model="eventDate" type="date" class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="mb-1 block text-xs font-semibold">Venue</label>
          <input v-model="venue" type="text" class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
        </div>
      </div>
      <button type="submit" class="btn-studio-dark">SUBMIT ENQUIRY →</button>
    </form>
  </div>
</template>
