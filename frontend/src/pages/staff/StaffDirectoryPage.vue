<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { profileApi, type StaffProfile } from '@/features/auth/api/profileApi';
import StatusBadge from '@/components/ui/StatusBadge.vue';

const staffList = ref<StaffProfile[]>([
  {
    staffId: 1,
    accountId: 2,
    fullName: 'Nadeesha Kumari',
    email: 'nadeesha@chestudio.lk',
    phone: '077 200 1001',
    role: 'PHOTOGRAPHER',
    jobTitle: 'Lead Portrait Photographer',
    skillArea: 'Editorial & Couple Portraits',
    availabilityStatus: 'AVAILABLE',
  },
  {
    staffId: 2,
    accountId: 3,
    fullName: 'Kavindi Ratnayake',
    email: 'kavindi@chestudio.lk',
    phone: '077 200 1002',
    role: 'EDITOR',
    jobTitle: 'Senior Retoucher & Colorist',
    skillArea: 'Lightroom, Capture One, DaVinci',
    availabilityStatus: 'BUSY',
  },
]);

onMounted(async () => {
  try {
    const data = await profileApi.listStaff();
    if (data.length) staffList.value = data;
  } catch {
    // Keep prototype fallback when backend is offline
  }
});
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">STAFF / DIRECTORY</div>
      <h1 class="mt-1 text-2xl font-bold">Studio Crew & Availability</h1>
    </div>

    <div class="studio-card overflow-x-auto">
      <table class="w-full text-left text-sm">
        <thead>
          <tr class="border-b border-studio-border text-[11px] uppercase tracking-wider text-studio-muted">
            <th class="py-2">Name</th>
            <th class="py-2">Role</th>
            <th class="py-2">Job Title</th>
            <th class="py-2">Skill Area</th>
            <th class="py-2">Availability</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="s in staffList" :key="s.staffId" class="border-b border-studio-border/60">
            <td class="py-3 font-semibold">{{ s.fullName }}</td>
            <td class="py-3 text-xs">{{ s.role }}</td>
            <td class="py-3">{{ s.jobTitle }}</td>
            <td class="py-3 text-xs text-studio-muted">{{ s.skillArea }}</td>
            <td class="py-3"><StatusBadge :status="s.availabilityStatus" /></td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
