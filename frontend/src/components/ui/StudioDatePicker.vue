<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue';
import StudioSelect from '@/components/ui/StudioSelect.vue';

const props = withDefaults(
  defineProps<{
    modelValue: string;
    mode?: 'date' | 'datetime';
    placeholder?: string;
    size?: 'sm' | 'md';
  }>(),
  {
    mode: 'date',
    placeholder: 'Select date',
    size: 'md',
  }
);

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void;
}>();

const open = ref(false);
const rootRef = ref<HTMLElement | null>(null);
const popupRef = ref<HTMLElement | null>(null);
const popupStyle = ref<Record<string, string>>({});

const initialDate = computed(() => {
  if (!props.modelValue) return new Date();
  const parsed = new Date(props.modelValue.length === 10 ? `${props.modelValue}T00:00:00` : props.modelValue);
  return Number.isNaN(parsed.getTime()) ? new Date() : parsed;
});

const viewYear = ref(initialDate.value.getFullYear());
const viewMonth = ref(initialDate.value.getMonth());
const selectedHour = ref(initialDate.value.getHours());
const selectedMinute = ref(initialDate.value.getMinutes());

watch(
  () => props.modelValue,
  (val) => {
    if (!val) return;
    const d = new Date(val.length === 10 ? `${val}T00:00:00` : val);
    if (!Number.isNaN(d.getTime())) {
      viewYear.value = d.getFullYear();
      viewMonth.value = d.getMonth();
      selectedHour.value = d.getHours();
      selectedMinute.value = d.getMinutes();
    }
  }
);

const MONTH_NAMES = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
];

const pad = (n: number) => String(n).padStart(2, '0');
const hourOptions = Array.from({ length: 24 }, (_, h) => ({ label: pad(h), value: h }));
const minuteOptions = [0, 15, 30, 45, 59].map((m) => ({ label: pad(m), value: m }));

const formattedDisplay = computed(() => {
  if (!props.modelValue) return props.placeholder;
  if (props.mode === 'date') return props.modelValue;
  const [datePart, timePart] = props.modelValue.split('T');
  return timePart ? `${datePart} · ${timePart.slice(0, 5)}` : datePart;
});

const calendarCells = computed(() => {
  const firstDay = new Date(viewYear.value, viewMonth.value, 1).getDay();
  const daysInMonth = new Date(viewYear.value, viewMonth.value + 1, 0).getDate();
  const cells: Array<{ day: number | null; iso: string | null }> = [];
  for (let i = 0; i < firstDay; i++) cells.push({ day: null, iso: null });
  for (let d = 1; d <= daysInMonth; d++) {
    cells.push({ day: d, iso: `${viewYear.value}-${pad(viewMonth.value + 1)}-${pad(d)}` });
  }
  return cells;
});

const selectedDatePart = computed(() => (props.modelValue ? props.modelValue.split('T')[0] : ''));

async function toggleOpen() {
  open.value = !open.value;
  if (open.value) {
    await nextTick();
    positionPopup();
  }
}

function positionPopup() {
  if (!rootRef.value) return;
  const rect = rootRef.value.getBoundingClientRect();
  const popupWidth = 288;
  const popupHeight = popupRef.value?.offsetHeight || (props.mode === 'datetime' ? 370 : 300);

  const spaceBelow = window.innerHeight - rect.bottom;
  const openAbove = spaceBelow < popupHeight + 12 && rect.top > popupHeight + 12;

  const top = openAbove
    ? Math.max(8, rect.top - popupHeight - 6)
    : Math.min(window.innerHeight - popupHeight - 8, rect.bottom + 6);

  const left = Math.min(Math.max(8, rect.left), window.innerWidth - popupWidth - 8);

  popupStyle.value = {
    position: 'fixed',
    top: `${top}px`,
    left: `${left}px`,
    width: `${popupWidth}px`,
    zIndex: '9999',
  };
}

function prevMonth() {
  if (viewMonth.value === 0) {
    viewMonth.value = 11;
    viewYear.value -= 1;
  } else {
    viewMonth.value -= 1;
  }
}

function nextMonth() {
  if (viewMonth.value === 11) {
    viewMonth.value = 0;
    viewYear.value += 1;
  } else {
    viewMonth.value += 1;
  }
}

function pickDay(iso: string) {
  if (props.mode === 'date') {
    emit('update:modelValue', iso);
    open.value = false;
  } else {
    emit('update:modelValue', `${iso}T${pad(selectedHour.value)}:${pad(selectedMinute.value)}`);
  }
}

function updateTime(h: number, m: number) {
  selectedHour.value = h;
  selectedMinute.value = m;
  const baseDate = selectedDatePart.value || `${viewYear.value}-${pad(viewMonth.value + 1)}-${pad(new Date().getDate())}`;
  emit('update:modelValue', `${baseDate}T${pad(h)}:${pad(m)}`);
}

function pickToday() {
  const now = new Date();
  const iso = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
  viewYear.value = now.getFullYear();
  viewMonth.value = now.getMonth();
  pickDay(iso);
}

function onDocClick(e: MouseEvent) {
  const target = e.target as Node;
  if (
    rootRef.value &&
    !rootRef.value.contains(target) &&
    (!popupRef.value || !popupRef.value.contains(target))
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
      <span class="truncate">{{ formattedDisplay }}</span>
      <svg class="h-3.5 w-3.5 shrink-0 text-studio-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <rect x="3" y="4" width="18" height="18" rx="2" />
        <line x1="16" y1="2" x2="16" y2="6" />
        <line x1="8" y1="2" x2="8" y2="6" />
        <line x1="3" y1="10" x2="21" y2="10" />
      </svg>
    </button>

    <Teleport to="body">
      <div
        v-if="open"
        ref="popupRef"
        :style="popupStyle"
        class="rounded-xl border border-studio-border bg-white p-3.5 shadow-xl"
        @click.stop
      >
        <div class="mb-2.5 flex items-center justify-between">
          <button type="button" class="flex h-7 w-7 items-center justify-center rounded-full border border-studio-border text-xs hover:bg-studio-stone" @click="prevMonth">‹</button>
          <div class="text-xs font-bold tracking-wider uppercase">{{ MONTH_NAMES[viewMonth] }} {{ viewYear }}</div>
          <button type="button" class="flex h-7 w-7 items-center justify-center rounded-full border border-studio-border text-xs hover:bg-studio-stone" @click="nextMonth">›</button>
        </div>

        <div class="mb-1 grid grid-cols-7 text-center text-[10px] font-bold tracking-wider text-studio-muted">
          <span>SU</span><span>MO</span><span>TU</span><span>WE</span><span>TH</span><span>FR</span><span>SA</span>
        </div>

        <div class="grid grid-cols-7 gap-0.5 text-center text-xs">
          <template v-for="(cell, idx) in calendarCells" :key="idx">
            <span v-if="!cell.day" />
            <button
              v-else
              type="button"
              :class="[
                'flex h-7 w-7 mx-auto items-center justify-center rounded-full transition',
                cell.iso === selectedDatePart
                  ? 'bg-studio-ink font-semibold text-white'
                  : 'text-studio-ink hover:bg-studio-stone',
              ]"
              @click="pickDay(cell.iso!)"
            >
              {{ cell.day }}
            </button>
          </template>
        </div>

        <div v-if="mode === 'datetime'" class="mt-2.5 border-t border-studio-border pt-2.5">
          <div class="mb-1.5 text-[10px] font-bold tracking-wider text-studio-muted">TIME (24H)</div>
          <div class="flex items-center gap-2">
            <StudioSelect
              :model-value="selectedHour"
              :options="hourOptions"
              size="sm"
              @update:model-value="updateTime(Number($event), selectedMinute)"
            />
            <span class="text-xs font-bold">:</span>
            <StudioSelect
              :model-value="selectedMinute"
              :options="minuteOptions"
              size="sm"
              @update:model-value="updateTime(selectedHour, Number($event))"
            />
          </div>
        </div>

        <div class="mt-2.5 flex items-center justify-between border-t border-studio-border pt-2 text-[11px] font-semibold">
          <button type="button" class="text-studio-muted hover:text-studio-ink" @click="pickToday">Today</button>
          <button type="button" class="rounded-full bg-studio-ink px-3 py-1 text-white" @click="open = false">Done</button>
        </div>
      </div>
    </Teleport>
  </div>
</template>
