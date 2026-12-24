<script setup lang="ts">
defineProps<{ title: string; open?: boolean }>();
</script>

<template>
  <details :open="open" class="group border-b border-teal/40 py-3">
    <summary class="flex items-center justify-between gap-3 py-1 text-[15px] font-semibold text-sage">
      <span>{{ title }}</span>
      <svg class="chev h-4 w-4 shrink-0 text-teal-light transition-transform" viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
        <path d="M6 3l5 5-5 5" stroke-linecap="round" stroke-linejoin="round" />
      </svg>
    </summary>
    <div class="pt-2 font-serif text-[15.5px] leading-relaxed text-fog/90">
      <slot />
    </div>
  </details>
</template>
