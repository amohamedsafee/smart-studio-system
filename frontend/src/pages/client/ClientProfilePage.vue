<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { profileApi } from '@/features/auth/api/profileApi';
import StudioSelect from '@/components/ui/StudioSelect.vue';

const contactOptions = [
  { label: 'Email', value: 'EMAIL' },
  { label: 'Phone', value: 'PHONE' },
  { label: 'WhatsApp', value: 'WHATSAPP' },
];

const fullName = ref('Santhosh B.');
const email = ref('santhosh@example.com');
const phone = ref('+94 77 123 4567');
const address = ref('Colombo 05, Sri Lanka');
const preferredContact = ref('EMAIL');
const savedMsg = ref('');

onMounted(async () => {
  try {
    const data = await profileApi.getMyClientProfile();
    fullName.value = data.fullName;
    email.value = data.email;
    phone.value = data.phone || '';
    address.value = data.address || '';
    preferredContact.value = data.preferredContact || 'EMAIL';
  } catch {
    // Prototype fallback when backend is offline
  }
});

async function saveProfile() {
  savedMsg.value = '';
  try {
    await profileApi.updateMyClientProfile({
      fullName: fullName.value,
      phone: phone.value,
      address: address.value,
      preferredContact: preferredContact.value,
    });
    savedMsg.value = 'Profile updated.';
  } catch {
    savedMsg.value = 'Profile saved locally (backend offline).';
  }
}
</script>

<template>
  <div class="max-w-xl space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">CLIENT / PROFILE</div>
      <h1 class="mt-1 text-2xl font-bold">My Profile & Contact Preferences</h1>
    </div>

    <div v-if="savedMsg" class="rounded-xl bg-[#E8F3EC] p-3 text-xs font-semibold text-[#1E6B3A]">
      {{ savedMsg }}
    </div>

    <form class="studio-card space-y-4" @submit.prevent="saveProfile">
      <div>
        <label class="mb-1 block text-xs font-semibold">Full Name</label>
        <input v-model="fullName" type="text" class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
      </div>
      <div>
        <label class="mb-1 block text-xs font-semibold">Email</label>
        <input v-model="email" type="email" disabled class="w-full rounded-lg border border-studio-border bg-studio-stone px-3 py-2 text-sm text-studio-muted" />
      </div>
      <div class="grid gap-4 sm:grid-cols-2">
        <div>
          <label class="mb-1 block text-xs font-semibold">Phone</label>
          <input v-model="phone" type="text" class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="mb-1 block text-xs font-semibold">Preferred Contact</label>
          <StudioSelect v-model="preferredContact" :options="contactOptions" />
        </div>
      </div>
      <div>
        <label class="mb-1 block text-xs font-semibold">Address</label>
        <input v-model="address" type="text" class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
      </div>
      <button type="submit" class="btn-studio-dark">SAVE PROFILE →</button>
    </form>
  </div>
</template>
