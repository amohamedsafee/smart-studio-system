<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router';
import { usePrototypeStore } from '@/stores/prototype';

const store = usePrototypeStore();
</script>

<template>
  <div class="flex min-h-screen bg-studio-ivory text-studio-ink">
    <aside class="w-60 shrink-0 border-r border-studio-border bg-white p-4">
      <div class="mb-5 border-b border-studio-border pb-4">
        <div class="inline-block border-[1.5px] border-studio-ink px-2 py-1 text-[11px] font-extrabold tracking-[0.12em]">
          CHĒ STUDIO OPS
        </div>
        <div class="mt-1.5 text-[11px] text-studio-muted">Role: {{ store.activeRole }}</div>
      </div>

      <nav class="flex flex-col gap-1 text-sm">
        <RouterLink
          to="/staff/enquiries"
          class="rounded-lg px-3 py-2 text-studio-muted hover:bg-studio-stone hover:text-studio-ink"
          active-class="bg-studio-stone font-semibold text-studio-ink"
        >
          Enquiry Inbox
        </RouterLink>
        <RouterLink
          to="/staff/bookings"
          class="rounded-lg px-3 py-2 text-studio-muted hover:bg-studio-stone hover:text-studio-ink"
          active-class="bg-studio-stone font-semibold text-studio-ink"
        >
          Booking Operations
        </RouterLink>
        <RouterLink
          to="/staff/my-tasks"
          class="rounded-lg px-3 py-2 text-studio-muted hover:bg-studio-stone hover:text-studio-ink"
          active-class="bg-studio-stone font-semibold text-studio-ink"
        >
          My Tasks
        </RouterLink>
        <RouterLink
          to="/staff/equipment"
          class="rounded-lg px-3 py-2 text-studio-muted hover:bg-studio-stone hover:text-studio-ink"
          active-class="bg-studio-stone font-semibold text-studio-ink"
        >
          Equipment Register
        </RouterLink>
        <RouterLink
          v-if="store.activeRole === 'ADMIN'"
          to="/admin/reports"
          class="mt-3 rounded-lg border-t border-studio-border px-3 pt-3 text-studio-muted hover:bg-studio-stone hover:text-studio-ink"
          active-class="bg-studio-stone font-semibold text-studio-ink"
        >
          Admin Reports
        </RouterLink>
      </nav>
    </aside>

    <main class="flex-1 p-8">
      <RouterView />
    </main>
  </div>
</template>
