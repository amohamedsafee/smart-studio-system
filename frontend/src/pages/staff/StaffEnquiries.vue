<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { enquiryApi, type AppointmentDto, type EnquiryDto } from '@/features/enquiries/api/enquiryApi';
import { bookingApi } from '@/features/bookings/api/bookingApi';
import StatusBadge from '@/components/ui/StatusBadge.vue';
import StudioDatePicker from '@/components/ui/StudioDatePicker.vue';

const filter = ref('ALL');
const enquiries = ref<EnquiryDto[]>([]);
const appointments = ref<AppointmentDto[]>([]);
const agreedAmounts = ref<Record<number, number>>({});
const suggestTargetId = ref<number | null>(null);
const suggestDateTime = ref('2027-01-11T14:00');
const statusMsg = ref('');
const errorMsg = ref('');

async function loadData() {
  try {
    const [enqData, apptData] = await Promise.all([
      enquiryApi.listEnquiries(),
      enquiryApi.listAppointments(),
    ]);
    enquiries.value = enqData;
    appointments.value = apptData;
  } catch {
    errorMsg.value = 'Failed to load enquiries and consultations.';
  }
}

onMounted(loadData);

async function convertToBooking(enq: EnquiryDto) {
  statusMsg.value = '';
  errorMsg.value = '';
  try {
    const amount = agreedAmounts.value[enq.enquiryId] || 45000;
    const bk = await bookingApi.convertEnquiry(enq.enquiryId, {
      eventDate: enq.eventDate,
      venue: enq.venue,
      agreedAmount: amount,
    });
    enq.status = 'ACCEPTED';
    statusMsg.value = `Converted ${enq.referenceCode} to Booking ${bk.referenceCode}`;
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Conversion failed.';
  }
}

async function handleAppointment(id: number, action: 'approve' | 'reject') {
  errorMsg.value = '';
  try {
    const updated = action === 'approve'
      ? await enquiryApi.approveAppointment(id)
      : await enquiryApi.rejectAppointment(id);
    const idx = appointments.value.findIndex((a) => a.appointmentId === id);
    if (idx >= 0) appointments.value[idx] = updated;
  } catch {
    errorMsg.value = 'Failed to update appointment.';
  }
}

async function submitSuggestion(id: number) {
  errorMsg.value = '';
  try {
    const startAt = `${suggestDateTime.value}:00`;
    const endAt = new Date(new Date(suggestDateTime.value).getTime() + 60 * 60 * 1000).toISOString().slice(0, 19);
    const updated = await enquiryApi.suggestAppointment(id, startAt, endAt);
    const idx = appointments.value.findIndex((a) => a.appointmentId === id);
    if (idx >= 0) appointments.value[idx] = updated;
    suggestTargetId.value = null;
    statusMsg.value = 'Suggested new consultation time.';
  } catch {
    errorMsg.value = 'Failed to suggest new time.';
  }
}
</script>

<template>
  <div class="space-y-6">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">STAFF / ENQUIRY INBOX</div>
      <h1 class="mt-1 text-2xl font-bold">Enquiries & Consultations</h1>
    </div>

    <div v-if="statusMsg" class="rounded-lg bg-[#E8F3EC] p-3 text-xs font-semibold text-[#1E6B3A]">{{ statusMsg }}</div>
    <div v-if="errorMsg" class="rounded-lg bg-[#FBEAE9] p-3 text-xs text-[#9E2A2B]">{{ errorMsg }}</div>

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
            <th class="py-2">Agreed LKR & Convert</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="enq in enquiries.filter((e) => filter === 'ALL' || e.status === filter)"
            :key="enq.enquiryId"
            class="border-b border-studio-border/60"
          >
            <td class="py-3 font-semibold">{{ enq.referenceCode }}</td>
            <td class="py-3">{{ enq.clientName }}</td>
            <td class="py-3">{{ enq.serviceTypeTitle }}</td>
            <td class="py-3">{{ enq.eventDate }}</td>
            <td class="py-3"><StatusBadge :status="enq.status" /></td>
            <td class="py-3">
              <div v-if="enq.status !== 'ACCEPTED'" class="flex items-center gap-2">
                <input
                  v-model.number="agreedAmounts[enq.enquiryId]"
                  type="number"
                  placeholder="45000"
                  class="w-24 rounded border border-studio-border px-2 py-1 text-xs"
                />
                <button class="btn-studio-outline" @click="convertToBooking(enq)">Convert →</button>
              </div>
              <span v-else class="text-xs text-studio-muted">Converted</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="appointments.length" class="studio-card space-y-3">
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">CONSULTATION REQUESTS (AT-03)</div>
      <div v-for="appt in appointments" :key="appt.appointmentId" class="space-y-2 rounded-lg bg-studio-stone p-3 text-sm">
        <div class="flex flex-wrap items-center justify-between gap-3">
          <div>
            <strong>{{ appt.enquiryReferenceCode }}</strong> · {{ appt.startAt }}
            <StatusBadge :status="appt.status" class="ml-2" />
          </div>
          <div class="flex gap-2">
            <button class="btn-studio-dark" @click="handleAppointment(appt.appointmentId, 'approve')">Approve</button>
            <button class="btn-studio-outline" @click="suggestTargetId = appt.appointmentId">Suggest Time</button>
            <button class="btn-studio-outline" @click="handleAppointment(appt.appointmentId, 'reject')">Reject</button>
          </div>
        </div>
        <div v-if="suggestTargetId === appt.appointmentId" class="flex flex-wrap items-center gap-2 pt-2">
          <div class="w-56">
            <StudioDatePicker v-model="suggestDateTime" mode="datetime" size="sm" />
          </div>
          <button class="btn-studio-dark" @click="submitSuggestion(appt.appointmentId)">Send Suggestion →</button>
        </div>
      </div>
    </div>
  </div>
</template>
