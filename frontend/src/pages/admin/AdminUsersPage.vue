<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { profileApi, type AccountSummary } from '@/features/auth/api/profileApi';
import type { Role } from '@/core/constants/studio';
import StatusBadge from '@/components/ui/StatusBadge.vue';
import StudioSelect from '@/components/ui/StudioSelect.vue';

const roleOptions = [
  { label: 'RECEPTIONIST', value: 'RECEPTIONIST' },
  { label: 'PHOTOGRAPHER', value: 'PHOTOGRAPHER' },
  { label: 'VIDEOGRAPHER', value: 'VIDEOGRAPHER' },
  { label: 'EDITOR', value: 'EDITOR' },
  { label: 'ACCOUNTANT', value: 'ACCOUNTANT' },
  { label: 'ADMIN', value: 'ADMIN' },
];

const accounts = ref<AccountSummary[]>([
  { accountId: 1, fullName: 'Studio Owner', email: 'admin@smartstudio.local', phone: '0777 16 40 00', role: 'ADMIN', active: true, createdAt: '2026-12-01' },
  { accountId: 2, fullName: 'Nadeesha Kumari', email: 'nadeesha@chestudio.lk', phone: '077 200 1001', role: 'PHOTOGRAPHER', active: true, createdAt: '2026-12-02' },
  { accountId: 3, fullName: 'Santhosh B.', email: 'santhosh@example.com', phone: '077 123 4567', role: 'CLIENT', active: true, createdAt: '2026-12-10' },
]);

const newName = ref('');
const newEmail = ref('');
const newPassword = ref('');
const newRole = ref<Role>('RECEPTIONIST');
const newTitle = ref('');
const statusMsg = ref('');

onMounted(async () => {
  try {
    accounts.value = await profileApi.listAccounts();
  } catch {
    // Prototype fallback
  }
});

async function createStaff() {
  statusMsg.value = '';
  try {
    const created = await profileApi.createStaffAccount({
      fullName: newName.value,
      email: newEmail.value,
      password: newPassword.value,
      role: newRole.value,
      jobTitle: newTitle.value || undefined,
    });
    accounts.value.unshift(created);
    newName.value = '';
    newEmail.value = '';
    newPassword.value = '';
    newTitle.value = '';
    statusMsg.value = 'Staff account created.';
  } catch {
    statusMsg.value = 'Saved in prototype state (connect backend to persist).';
  }
}
</script>

<template>
  <div class="space-y-6">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">ADMIN / USER MANAGEMENT</div>
      <h1 class="mt-1 text-2xl font-bold">Accounts & Role Permissions</h1>
    </div>

    <form class="studio-card grid gap-3 sm:grid-cols-5" @submit.prevent="createStaff">
      <input v-model="newName" required placeholder="Full Name" class="rounded-lg border border-studio-border px-3 py-2 text-sm" />
      <input v-model="newEmail" type="email" required placeholder="Email" class="rounded-lg border border-studio-border px-3 py-2 text-sm" />
      <input v-model="newPassword" type="password" minlength="8" required placeholder="Temp Password" class="rounded-lg border border-studio-border px-3 py-2 text-sm" />
      <StudioSelect v-model="newRole" :options="roleOptions" />
      <button type="submit" class="btn-studio-dark justify-center">+ CREATE STAFF</button>
    </form>

    <div v-if="statusMsg" class="rounded-lg bg-[#E8F3EC] p-3 text-xs font-semibold text-[#1E6B3A]">{{ statusMsg }}</div>

    <div class="studio-card overflow-x-auto">
      <table class="w-full text-left text-sm">
        <thead>
          <tr class="border-b border-studio-border text-[11px] uppercase tracking-wider text-studio-muted">
            <th class="py-2">Name</th>
            <th class="py-2">Email</th>
            <th class="py-2">Role</th>
            <th class="py-2">Status</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="acc in accounts" :key="acc.accountId" class="border-b border-studio-border/60">
            <td class="py-3 font-semibold">{{ acc.fullName }}</td>
            <td class="py-3">{{ acc.email }}</td>
            <td class="py-3 text-xs font-semibold">{{ acc.role }}</td>
            <td class="py-3"><StatusBadge :status="acc.active ? 'ACTIVE' : 'INACTIVE'" /></td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
