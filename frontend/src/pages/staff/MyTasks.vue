<script setup lang="ts">
import { usePrototypeStore } from '@/stores/prototype';
import StatusBadge from '@/components/ui/StatusBadge.vue';

const store = usePrototypeStore();
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">STAFF / MY TASKS (AT-05)</div>
      <h1 class="mt-1 text-2xl font-bold">Production Checklists</h1>
    </div>

    <div class="studio-card overflow-x-auto">
      <table class="w-full text-left text-sm">
        <thead>
          <tr class="border-b border-studio-border text-[11px] uppercase tracking-wider text-studio-muted">
            <th class="py-2">Task</th>
            <th class="py-2">Booking</th>
            <th class="py-2">Phase</th>
            <th class="py-2">Priority</th>
            <th class="py-2">Status (Click to Cycle)</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="task in store.tasks" :key="task.id" class="border-b border-studio-border/60">
            <td class="py-3 font-medium">{{ task.taskName }}</td>
            <td class="py-3">{{ task.bookingRef }}</td>
            <td class="py-3 text-xs">{{ task.phase }}</td>
            <td class="py-3"><StatusBadge :status="task.priority" /></td>
            <td class="py-3">
              <button class="cursor-pointer" @click="store.cycleTaskStatus(task.id)">
                <StatusBadge :status="task.status" />
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
