<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue';

export interface SelectOption {
  label: string;
  value: string | number | undefined;
}

const props = withDefaults(
  defineProps<{
    modelValue: string | number | undefined;
    options: SelectOption[];
    placeholder?: string;
    size?: 'sm' | 'md';
  }>(),
  {
    placeholder: 'Select...',
    size: 'md',
  }
);

const emit = defineEmits<{
  (e: 'update:modelValue', value: string | number | undefined): void;
}>();

const open = ref(false);
const rootRef = ref<HTMLElement | null>(null);
const menuRef = ref<HTMLElement | null>(null);
const menuStyle = ref<Record<string, string>>({});

const selectedLabel = computed(() => {
  const found = props.options.find((o) => o.value === props.modelValue);
  return found ? found.label : props.placeholder;
});

async function toggleOpen() {
  open.value = !open.value;
  if (open.value) {
    await nextTick();
    positionMenu();
  }
}

function positionMenu() {
  if (!rootRef.value) return;
  const rect = rootRef.value.getBoundingClientRect();
  const menuHeight = Math.min(224, menuRef.value?.scrollHeight || 180);
  const spaceBelow = window.innerHeight - rect.bottom;
  const openAbove = spaceBelow < menuHeight + 10 && rect.top > menuHeight + 10;

  menuStyle.value = {
    position: 'fixed',
    top: openAbove ? `${Math.max(8, rect.top - menuHeight - 6)}px` : `${rect.bottom + 6}px`,
    left: `${rect.left}px`,
    width: `${rect.width}px`,
    zIndex: '10000',
  };
}

function selectOption(opt: SelectOption) {
  emit('update:modelValue', opt.value);
  open.value = false;
}

function onDocClick(e: MouseEvent) {
  const target = e.target as Node;
  if (
    rootRef.value &&
    !rootRef.value.contains(target) &&
    (!menuRef.value || !menuRef.value.contains(target))
  ) {
    open.value = false;
  }
}

onMounted(() => document.addEventListener('click', onDocClick));
onBeforeUnmount(() => document.removeEventListener('click', onDocClick));
</script>

<template>
  <div ref="rootRef" class="relative w-full">
    <button
      type="button"
      :class="[
        'flex w-full items-center justify-between gap-2 rounded-lg border border-studio-border bg-white text-left transition focus:border-studio-ink focus:outline-none',
        size === 'sm' ? 'px-2.5 py-1.5 text-xs' : 'px-3 py-2 text-sm',
      ]"
      @click.stop="toggleOpen"
    >
      <span class="truncate">{{ selectedLabel }}</span>
      <svg
        class="h-3.5 w-3.5 shrink-0 text-studio-muted transition-transform"
        :class="{ 'rotate-180': open }"
        viewBox="0 0 20 20"
        fill="currentColor"
      >
        <path
          fill-rule="evenodd"
          d="M5.23 7.21a.75.75 0 011.06.02L10 11.168l3.71-3.938a.75.75 0 111.08 1.04l-4.25 4.5a.75.75 0 01-1.08 0l-4.25-4.5a.75.75 0 01.02-1.06z"
          clip-rule="evenodd"
        />
      </svg>
    </button>

    <Teleport to="body">
      <div
        v-if="open"
        ref="menuRef"
        :style="menuStyle"
        class="max-h-56 overflow-y-auto rounded-xl border border-studio-border bg-white p-1 shadow-xl"
        @click.stop
      >
        <button
          v-for="(opt, idx) in options"
          :key="idx"
          type="button"
          :class="[
            'flex w-full items-center justify-between rounded-lg px-3 py-2 text-left transition',
            size === 'sm' ? 'text-xs' : 'text-sm',
            opt.value === modelValue
              ? 'bg-studio-ink font-semibold text-white'
              : 'text-studio-ink hover:bg-studio-stone',
          ]"
          @click="selectOption(opt)"
        >
          <span class="truncate">{{ opt.label }}</span>
          <span v-if="opt.value === modelValue" class="text-[10px]">✓</span>
        </button>
      </div>
    </Teleport>
  </div>
</template>
