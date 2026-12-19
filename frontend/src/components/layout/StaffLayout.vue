<script setup lang="ts">
import { RouterLink, RouterView, useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import NotificationBell from '@/components/ui/NotificationBell.vue';

const auth = useAuthStore();
const router = useRouter();

async function handleLogout() {
  await auth.logout();
  router.push('/login');
}
</script>

<template>
  <div class="flex min-h-screen bg-studio-ivory text-studio-ink">
    <aside class="flex w-60 shrink-0 flex-col justify-between border-r border-studio-border bg-white p-4">
      <div>
        <div class="mb-5 flex items-center gap-3 border-b border-studio-border pb-4">
          <img src="/studio99-logo.png" alt="STUDIO 99" class="h-14 w-auto shrink-0 object-contain" />
          <div class="min-w-0">
            <div class="truncate text-xs font-semibold">{{ auth.user?.fullName }}</div>
            <div class="text-[11px] text-studio-muted">Role: {{ auth.user?.role }}</div>
          </div>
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
            to="/staff/directory"
            class="rounded-lg px-3 py-2 text-studio-muted hover:bg-studio-stone hover:text-studio-ink"
            active-class="bg-studio-stone font-semibold text-studio-ink"
          >
            Staff Directory
          </RouterLink>
          <template v-if="auth.isAdmin">
            <div class="mt-3 border-t border-studio-border pt-3 text-[10px] font-bold tracking-wider text-studio-muted">ADMIN</div>
            <RouterLink
              to="/admin/users"
              class="rounded-lg px-3 py-2 text-studio-muted hover:bg-studio-stone hover:text-studio-ink"
              active-class="bg-studio-stone font-semibold text-studio-ink"
            >
              User Management
            </RouterLink>
            <RouterLink
              to="/admin/reports"
              class="rounded-lg px-3 py-2 text-studio-muted hover:bg-studio-stone hover:text-studio-ink"
              active-class="bg-studio-stone font-semibold text-studio-ink"
            >
              Admin Reports
            </RouterLink>
          </template>
        </nav>
      </div>

      <div class="border-t border-studio-border pt-4">
        <button class="btn-studio-outline w-full justify-center" @click="handleLogout">
          SIGN OUT
        </button>
      </div>
    </aside>

    <div class="flex flex-1 flex-col">
      <header class="flex items-center justify-end border-b border-studio-border bg-white px-8 py-3">
        <NotificationBell />
      </header>
      <main class="flex-1 p-8">
        <RouterView />
      </main>
    </div>
  </div>
</template>
