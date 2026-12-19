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
  <div class="min-h-screen bg-studio-ivory text-studio-ink">
    <header class="border-b border-studio-border bg-white px-6 py-3.5">
      <div class="mx-auto flex max-w-6xl items-center justify-between">
        <RouterLink to="/client/dashboard" class="flex items-center gap-3">
          <img src="/studio99-mark.png" alt="STUDIO 99" class="h-11 w-auto object-contain" />
          <span class="text-sm font-bold tracking-[0.22em]">STUDIO 99</span>
        </RouterLink>

        <nav class="hidden gap-6 text-xs font-semibold tracking-wider text-studio-muted md:flex">
          <RouterLink to="/client/dashboard" active-class="text-studio-ink underline underline-offset-4">DASHBOARD</RouterLink>
          <RouterLink to="/client/enquiries" active-class="text-studio-ink underline underline-offset-4">MY ENQUIRIES</RouterLink>
          <RouterLink to="/client/bookings" active-class="text-studio-ink underline underline-offset-4">MY BOOKINGS</RouterLink>
          <RouterLink to="/client/profile" active-class="text-studio-ink underline underline-offset-4">PROFILE</RouterLink>
        </nav>

        <div class="flex items-center gap-3">
          <NotificationBell />
          <RouterLink to="/client/enquiries/new" class="btn-studio-dark">
            BOOK A SESSION <span>→</span>
          </RouterLink>
          <button
            class="text-xs font-semibold text-studio-muted hover:text-studio-ink"
            @click="handleLogout"
          >
            SIGN OUT
          </button>
        </div>
      </div>
    </header>

    <main class="mx-auto max-w-6xl px-6 py-8">
      <RouterView />
    </main>
  </div>
</template>
