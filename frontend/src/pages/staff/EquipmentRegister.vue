<script setup lang="ts">
import { usePrototypeStore } from '@/stores/prototype';
import StatusBadge from '@/components/ui/StatusBadge.vue';

const store = usePrototypeStore();
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">STAFF / EQUIPMENT REGISTER</div>
      <h1 class="mt-1 text-2xl font-bold">Studio Assets & Availability</h1>
    </div>

    <div class="studio-card overflow-x-auto">
      <table class="w-full text-left text-sm">
        <thead>
          <tr class="border-b border-studio-border text-[11px] uppercase tracking-wider text-studio-muted">
            <th class="py-2">Asset Code</th>
            <th class="py-2">Item Name</th>
            <th class="py-2">Category</th>
            <th class="py-2">Condition</th>
            <th class="py-2">Availability</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in store.equipment" :key="item.id" class="border-b border-studio-border/60">
            <td class="py-3 font-semibold">{{ item.assetCode }}</td>
            <td class="py-3">{{ item.itemName }}</td>
            <td class="py-3">{{ item.category }}</td>
            <td class="py-3"><StatusBadge :status="item.condition" /></td>
            <td class="py-3 text-xs">{{ item.availability }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
