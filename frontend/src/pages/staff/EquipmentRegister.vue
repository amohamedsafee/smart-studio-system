<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { operationsApi, type EquipmentDto } from '@/features/operations/api/operationsApi';
import StatusBadge from '@/components/ui/StatusBadge.vue';
import StudioSelect from '@/components/ui/StudioSelect.vue';

const categoryOptions = [
  { label: 'camera', value: 'camera' },
  { label: 'lens', value: 'lens' },
  { label: 'lighting', value: 'lighting' },
  { label: 'audio', value: 'audio' },
];

const conditionOptions = [
  { label: 'GOOD', value: 'GOOD' },
  { label: 'NEEDS_REPAIR', value: 'NEEDS_REPAIR' },
  { label: 'DAMAGED', value: 'DAMAGED' },
  { label: 'RETIRED', value: 'RETIRED' },
];

const items = ref<EquipmentDto[]>([]);
const assetCode = ref('');
const itemName = ref('');
const category = ref('camera');
const errorMsg = ref('');
const statusMsg = ref('');

async function loadEquipment() {
  try {
    items.value = await operationsApi.listEquipment();
  } catch {
    errorMsg.value = 'Failed to load equipment register.';
  }
}

onMounted(loadEquipment);

async function registerItem() {
  errorMsg.value = '';
  statusMsg.value = '';
  try {
    const created = await operationsApi.registerEquipment({
      assetCode: assetCode.value,
      itemName: itemName.value,
      category: category.value,
    });
    items.value.unshift(created);
    assetCode.value = '';
    itemName.value = '';
    statusMsg.value = `Registered ${created.assetCode}.`;
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Failed to register equipment.';
  }
}

async function updateCondition(item: EquipmentDto, condition: EquipmentDto['conditionStatus']) {
  errorMsg.value = '';
  try {
    const updated = await operationsApi.updateEquipmentCondition(item.equipmentId, condition);
    const idx = items.value.findIndex((i) => i.equipmentId === item.equipmentId);
    if (idx >= 0) items.value[idx] = updated;
  } catch {
    errorMsg.value = 'Failed to update equipment condition.';
  }
}
</script>

<template>
  <div class="space-y-5">
    <div>
      <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">STAFF / EQUIPMENT REGISTER</div>
      <h1 class="mt-1 text-2xl font-bold">Studio Assets & Condition</h1>
    </div>

    <form class="studio-card grid gap-3 sm:grid-cols-4" @submit.prevent="registerItem">
      <input v-model="assetCode" required placeholder="Asset Code (e.g. CAM-002)" class="rounded-lg border border-studio-border px-3 py-2 text-sm" />
      <input v-model="itemName" required placeholder="Item Name" class="rounded-lg border border-studio-border px-3 py-2 text-sm" />
      <StudioSelect v-model="category" :options="categoryOptions" />
      <button type="submit" class="btn-studio-dark justify-center">+ REGISTER ASSET</button>
    </form>

    <div v-if="statusMsg" class="rounded-lg bg-[#E8F3EC] p-3 text-xs font-semibold text-[#1E6B3A]">{{ statusMsg }}</div>
    <div v-if="errorMsg" class="rounded-lg bg-[#FBEAE9] p-3 text-xs text-[#9E2A2B]">{{ errorMsg }}</div>

    <div class="studio-card overflow-x-auto">
      <table class="w-full text-left text-sm">
        <thead>
          <tr class="border-b border-studio-border text-[11px] uppercase tracking-wider text-studio-muted">
            <th class="py-2">Asset Code</th>
            <th class="py-2">Item Name</th>
            <th class="py-2">Category</th>
            <th class="py-2">Condition</th>
            <th class="py-2">Update Condition</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.equipmentId" class="border-b border-studio-border/60">
            <td class="py-3 font-semibold">{{ item.assetCode }}</td>
            <td class="py-3">{{ item.itemName }}</td>
            <td class="py-3">{{ item.category }}</td>
            <td class="py-3"><StatusBadge :status="item.conditionStatus" /></td>
            <td class="py-3 w-40">
              <StudioSelect
                :model-value="item.conditionStatus"
                :options="conditionOptions"
                size="sm"
                @update:model-value="updateCondition(item, $event as EquipmentDto['conditionStatus'])"
              />
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
