<script setup lang="ts">
import { RouterView, useRouter } from 'vue-router';
import { usePrototypeStore } from '@/stores/prototype';
import type { Role } from '@/core/constants/studio';

const store = usePrototypeStore();
const router = useRouter();

function switchRole(role: Role) {
  store.activeRole = role;
  if (role === 'CLIENT') {
    router.push('/client/dashboard');
  } else if (role === 'ADMIN') {
    router.push('/admin/reports');
  } else {
    router.push('/staff/enquiries');
  }
}
</script>

<template>
  <div class="sticky top-0 z-50 flex flex-wrap items-center justify-between gap-2 bg-studio-ink px-5 py-2 text-xs text-white">
    <div class="font-semibold tracking-wider">CHĒ STUDIO — Clickable Vue 3 Prototype</div>
    <div class="flex flex-wrap items-center gap-1.5">
      <span class="mr-1 text-white/60">Preview Role:</span>
      <button
        v-for="r in (['CLIENT', 'RECEPTIONIST', 'PHOTOGRAPHER', 'ADMIN'] as Role[])"
        :key="r"
        :class="[
          'rounded-full border px-3 py-1 text-[11px] font-semibold transition',
          store.activeRole === r ? 'border-white bg-white text-studio-ink' : 'border-white/30 text-white/80 hover:border-white',
        ]"
        @click="switchRole(r)"
      >
        {{ r }}
      </button>
    </div>
  </div>
  <RouterView />
</template>
