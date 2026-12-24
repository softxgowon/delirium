<script setup lang="ts">
import type { AtomCard } from '~/types/drug';
import { ATOM_COLOR, DEFAULT_COLOR } from '~/utils/chem';

const props = defineProps<{ card: AtomCard; x: number; y: number; width: number; height: number }>();

const WIDTH = 300;
const style = computed(() => {
  const left = props.x + 18 + WIDTH > props.width ? props.x - 18 - WIDTH : props.x + 18;
  const top = Math.min(Math.max(8, props.y - 20), Math.max(8, props.height - 380));
  return { left: `${Math.max(8, left)}px`, top: `${top}px`, width: `${WIDTH}px` };
});
</script>

<template>
  <aside class="pointer-events-none absolute z-20 rounded-2xl border border-teal-light/60 bg-ink/95 p-4 shadow-2xl backdrop-blur" :style="style" role="tooltip">
    <div class="flex items-center gap-3">
      <div class="flex h-12 w-12 items-center justify-center rounded-xl text-xl font-semibold text-ink" :style="{ background: ATOM_COLOR[card.symbol] ?? DEFAULT_COLOR }">
        {{ card.symbol }}
      </div>
      <div>
        <p class="text-base font-semibold">{{ card.name }}</p>
        <p class="text-xs text-stone">{{ card.count }} атомов · {{ card.sharePercent }}% массы</p>
      </div>
    </div>
    <dl class="mt-3 space-y-2.5 text-[13px] leading-snug">
      <div>
        <dt class="font-semibold text-sage">Роль в препарате</dt>
        <dd class="text-fog/85">{{ card.drugNote ?? card.role }}</dd>
      </div>
      <div v-if="card.drugNote">
        <dt class="font-semibold text-sage">Роль в химии</dt>
        <dd class="text-fog/85">{{ card.role }}</dd>
      </div>
      <div>
        <dt class="font-semibold text-sage">Влияние на организм</dt>
        <dd class="text-fog/85">{{ card.bodyEffect }}</dd>
      </div>
      <div>
        <dt class="font-semibold text-sage">Дозировка</dt>
        <dd class="text-fog/85">
          В максимальной суточной дозе препарата содержится около {{ card.mgInMaxDose }} мг элемента. {{ card.dailyIntake }}
        </dd>
      </div>
      <div v-if="card.facts.length">
        <dt class="font-semibold text-sage">Интересный факт</dt>
        <dd class="text-fog/85">{{ card.facts[0] }}</dd>
      </div>
    </dl>
  </aside>
</template>
