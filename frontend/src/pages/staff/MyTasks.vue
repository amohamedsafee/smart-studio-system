<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { operationsApi, type TaskDto } from '@/features/operations/api/operationsApi';
import StatusBadge from '@/components/ui/StatusBadge.vue';

const tasks = ref<TaskDto[]>([]);
const loading = ref(true);
const errorMsg = ref('');

onMounted(async () => {
  try {
    tasks.value = await operationsApi.myTasks();
  } catch {
    errorMsg.value = 'Failed to load assigned tasks.';
  } finally {
    loading.value = false;
  }
});

async function cycleTask(task: TaskDto) {
  const order: TaskDto['status'][] = ['TODO', 'IN_PROGRESS', 'DONE'];
  const nextStatus = order[(order.indexOf(task.status) + 1) % order.length];
  errorMsg.value = '';
  try {
    const updated = await operationsApi.updateTaskStatus(task.taskId, nextStatus);
    const idx = tasks.value.findIndex((t) => t.taskId === task.taskId);
    if (idx >= 0) tasks.value[idx] = updated;
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Unable to update task.';
  }
}
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">STAFF / MY TASKS (AT-05)</div>
      <h1 class="mt-1 text-2xl font-bold">Production Checklists</h1>
    </div>

    <div v-if="errorMsg" class="rounded-lg bg-[#FBEAE9] p-3 text-xs text-[#9E2A2B]">{{ errorMsg }}</div>
    <div v-if="loading" class="studio-card text-sm text-studio-muted">Loading your tasks...</div>
    <div v-else-if="!tasks.length" class="studio-card text-sm text-studio-muted">No tasks assigned to you yet.</div>

    <div v-else class="studio-card overflow-x-auto">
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
          <tr v-for="task in tasks" :key="task.taskId" class="border-b border-studio-border/60">
            <td class="py-3 font-medium">{{ task.taskName }}</td>
            <td class="py-3">{{ task.bookingRef }}</td>
            <td class="py-3 text-xs">{{ task.phase }}</td>
            <td class="py-3"><StatusBadge :status="task.priority" /></td>
            <td class="py-3">
              <button class="cursor-pointer" @click="cycleTask(task)">
                <StatusBadge :status="task.status" />
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
