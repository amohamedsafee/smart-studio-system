<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { usePrototypeStore } from '@/stores/prototype';
import { enquiryApi, type ServiceTypeItem } from '@/features/enquiries/api/enquiryApi';
import StudioSelect from '@/components/ui/StudioSelect.vue';
import StudioDatePicker from '@/components/ui/StudioDatePicker.vue';

const store = usePrototypeStore();
const services = ref<ServiceTypeItem[]>([
  { serviceTypeId: 1, title: 'Individual Portraits', description: null, defaultDuration: 60, activeFlag: true },
  { serviceTypeId: 2, title: 'Couple Portraits', description: null, defaultDuration: 90, activeFlag: true },
  { serviceTypeId: 3, title: 'Family / Group Portraits', description: null, defaultDuration: 120, activeFlag: true },
  { serviceTypeId: 4, title: 'Fashion Shoot', description: null, defaultDuration: 180, activeFlag: true },
]);

const selectedServiceId = ref<number>(2);
const serviceOptions = computed(() =>
  services.value.map((s) => ({ label: `${s.title} (${s.defaultDuration} mins)`, value: s.serviceTypeId }))
);
const eventDate = ref('2027-02-14');
const venue = ref('STUDIO 99 Colombo');
const details = ref('');
const requestConsultation = ref(true);
const consultDateTime = ref('2027-01-10T10:00');
const submittedRef = ref('');

onMounted(async () => {
  try {
    const data = await enquiryApi.listServiceTypes();
    if (data.length) {
      services.value = data;
      selectedServiceId.value = data[0].serviceTypeId;
    }
  } catch {
    // Prototype fallback
  }
});

async function submitEnquiry() {
  try {
    const created = await enquiryApi.createEnquiry({
      serviceTypeId: selectedServiceId.value,
      eventDate: eventDate.value,
      venue: venue.value,
      details: details.value,
      source: 'Client Portal',
    });
    if (requestConsultation.value && consultDateTime.value) {
      const startAt = `${consultDateTime.value}:00`;
      const endDate = new Date(new Date(consultDateTime.value).getTime() + 60 * 60 * 1000);
      const endAt = endDate.toISOString().slice(0, 19);
      await enquiryApi.requestAppointment({ enquiryId: created.enquiryId, startAt, endAt });
    }
    submittedRef.value = created.referenceCode;
  } catch {
    const svc = services.value.find((s) => s.serviceTypeId === selectedServiceId.value);
    const created = store.addEnquiry({
      serviceType: svc?.title || 'Couple Portraits',
      eventDate: eventDate.value,
      venue: venue.value,
    });
    submittedRef.value = created.referenceCode;
  }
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
        <StudioSelect v-model="selectedServiceId" :options="serviceOptions" />
      </div>
      <div class="grid gap-4 sm:grid-cols-2">
        <div>
          <label class="mb-1 block text-xs font-semibold">Preferred Event Date</label>
          <StudioDatePicker v-model="eventDate" mode="date" />
        </div>
        <div>
          <label class="mb-1 block text-xs font-semibold">Venue</label>
          <input v-model="venue" type="text" class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
        </div>
      </div>
      <div>
        <label class="mb-1 block text-xs font-semibold">Notes & Preferences</label>
        <textarea v-model="details" rows="2" class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
      </div>
      <div class="rounded-lg bg-studio-stone p-3 text-xs space-y-2">
        <label class="flex items-center gap-2 font-semibold">
          <input v-model="requestConsultation" type="checkbox" />
          Request a studio consultation appointment
        </label>
        <StudioDatePicker
          v-if="requestConsultation"
          v-model="consultDateTime"
          mode="datetime"
          size="sm"
        />
      </div>
      <button type="submit" class="btn-studio-dark">SUBMIT ENQUIRY →</button>
    </form>
  </div>
</template>
