<template>
  <div class="space-y-5">
    <div class="flex items-center justify-between">
      <div>
        <div class="text-[11px] font-bold tracking-[0.12em] text-studio-muted">04 / PROTECTED MEDIA HANDOVER</div>
        <h1 class="mt-1 text-2xl font-bold">Delivered Gallery — BK-2026-094</h1>
      </div>
      <span class="rounded-full bg-[#FDF4E3] px-3 py-1 text-xs font-semibold text-[#9A6312]">
        Signed URLs expire in 14 days
      </span>
    </div>

    <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
      <div v-for="file in ['Portrait_01.jpg', 'Portrait_02.jpg', 'Portrait_03.jpg', 'Highlight_Reel.mp4']" :key="file" class="studio-card text-center">
        <div class="mb-3 rounded-lg bg-studio-stone py-10 text-xs font-semibold text-studio-muted">{{ file }}</div>
        <button class="btn-studio-outline">Download</button>
      </div>
    </div>
  </div>
</template>
