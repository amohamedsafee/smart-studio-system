<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { operationsApi } from '@/features/operations/api/operationsApi';

interface Notif {
  notificationId: number;
  message: string;
  readAt: string | null;
}

const open = ref(false);
const items = ref<Notif[]>([]);

onMounted(async () => {
  try {
    items.value = await operationsApi.listNotifications();
  } catch {
    items.value = [];
  }
});

async function markRead(n: Notif) {
  n.readAt = new Date().toISOString();
  try {
    await operationsApi.markNotificationRead(n.notificationId);
  } catch {
    // Ignore
  }
}
</script>

<template>
  <div class="relative">
    <button
      class="rounded-full border border-studio-border bg-white px-3 py-1 text-xs font-semibold hover:bg-studio-stone"
      @click="open = !open"
    >
      Alerts ({{ items.filter((i) => !i.readAt).length }})
    </button>
    <div
      v-if="open"
      class="absolute right-0 z-40 mt-2 w-72 rounded-xl border border-studio-border bg-white p-3 shadow-lg"
    >
      <div class="mb-2 text-[11px] font-bold tracking-wider text-studio-muted">NOTIFICATIONS</div>
      <div v-if="!items.length" class="py-2 text-xs text-studio-muted">No notifications yet.</div>
      <div v-for="n in items" :key="n.notificationId" class="border-b border-studio-border/60 py-2 text-xs last:border-0">
        <div :class="n.readAt ? 'text-studio-muted' : 'font-semibold'">{{ n.message }}</div>
        <button v-if="!n.readAt" class="mt-1 text-[11px] underline" @click="markRead(n)">Mark as read</button>
      </div>
    </div>
  </div>
</template>
