<script setup lang="ts">
import { ATOM_COLOR, DEFAULT_COLOR } from '~/utils/chem';

const store = useDrugStore();
</script>

<template>
  <ul class="flex flex-wrap gap-1.5" aria-label="Элементы в молекуле">
    <li v-for="s in store.stats" :key="s.symbol">
      <button
        type="button"
        class="flex items-center gap-1.5 rounded-full border px-2.5 py-1 text-xs transition-colors"
        :class="store.focusElement === s.symbol ? 'border-teal-light bg-teal/50' : 'border-teal/60 bg-ink/50 hover:bg-teal/30'"
        :aria-pressed="store.focusElement === s.symbol"
        @mouseenter="store.focusElement = s.symbol"
        @mouseleave="store.focusElement = null"
        @focus="store.focusElement = s.symbol"
        @blur="store.focusElement = null"
      >
        <span class="h-2.5 w-2.5 rounded-full" :style="{ background: ATOM_COLOR[s.symbol] ?? DEFAULT_COLOR }" />
        <span class="font-semibold">{{ s.symbol }}</span>
        <span class="text-stone">×{{ s.count }}</span>
      </button>
    </li>
  </ul>
</template>
