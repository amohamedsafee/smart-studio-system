<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { usePrototypeStore } from '@/stores/prototype';
import { enquiryApi, type AppointmentDto, type EnquiryDto } from '@/features/enquiries/api/enquiryApi';
import StatusBadge from '@/components/ui/StatusBadge.vue';

const proto = usePrototypeStore();
const enquiries = ref<EnquiryDto[]>([]);
const appointments = ref<AppointmentDto[]>([]);

onMounted(async () => {
  try {
    const [enqData, apptData] = await Promise.all([
      enquiryApi.listEnquiries(),
      enquiryApi.listAppointments(),
    ]);
    enquiries.value = enqData;
    appointments.value = apptData;
  } catch {
    enquiries.value = proto.enquiries.map((e) => ({
      enquiryId: e.id,
      referenceCode: e.referenceCode,
      clientId: 1,
      clientName: e.clientName,
      serviceTypeId: 1,
      serviceTypeTitle: e.serviceType,
      eventDate: e.eventDate,
      venue: e.venue,
      details: null,
      source: e.source,
      status: e.status,
      createdAt: '',
    }));
  }
});
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">CLIENT / MY ENQUIRIES</div>
        <h1 class="mt-1 text-2xl font-bold">Enquiries & Consultation Appointments</h1>
      </div>
      <RouterLink to="/client/enquiries/new" class="btn-studio-dark">+ NEW ENQUIRY →</RouterLink>
    </div>

    <div class="studio-card overflow-x-auto">
      <table class="w-full text-left text-sm">
        <thead>
          <tr class="border-b border-studio-border text-[11px] uppercase tracking-wider text-studio-muted">
            <th class="py-2">Reference</th>
            <th class="py-2">Service</th>
            <th class="py-2">Event Date</th>
            <th class="py-2">Venue</th>
            <th class="py-2">Status</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="enq in enquiries" :key="enq.enquiryId" class="border-b border-studio-border/60">
            <td class="py-3 font-semibold">{{ enq.referenceCode }}</td>
            <td class="py-3">{{ enq.serviceTypeTitle }}</td>
            <td class="py-3">{{ enq.eventDate }}</td>
            <td class="py-3 text-studio-muted">{{ enq.venue }}</td>
            <td class="py-3"><StatusBadge :status="enq.status" /></td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="appointments.length" class="studio-card">
      <div class="mb-3 text-[11px] font-bold tracking-[0.12em] text-studio-muted">CONSULTATION APPOINTMENTS</div>
      <div class="space-y-2 text-sm">
        <div v-for="appt in appointments" :key="appt.appointmentId" class="flex items-center justify-between rounded-lg bg-studio-stone p-3">
          <div>
            <strong>{{ appt.enquiryReferenceCode }}</strong> · {{ appt.startAt }}
          </div>
          <StatusBadge :status="appt.status" />
        </div>
      </div>
    </div>
  </div>
</template>
