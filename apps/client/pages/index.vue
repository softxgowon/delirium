<script setup lang="ts">
import type { HoverEvent } from '~/utils/molecule-scene';

const store = useDrugStore();
const stage = ref<HTMLElement | null>(null);
const hover = ref<HoverEvent>({ atomIndex: null, x: 0, y: 0 });
const bounds = reactive({ w: 0, h: 0 });

function onHover(e: HoverEvent) {
  hover.value = e;
  store.hoveredAtom = e.atomIndex;
  if (stage.value) {
    bounds.w = stage.value.clientWidth;
    bounds.h = stage.value.clientHeight;
  }
}

onMounted(() => store.bootstrap());
</script>

<template>
  <div class="mx-auto flex min-h-screen max-w-[1500px] flex-col px-4 pb-6 pt-4 sm:px-6">
    <header class="flex flex-col gap-4 pb-4 lg:flex-row lg:items-center lg:justify-between">
      <a href="." class="brand flex items-center gap-4" aria-label="Delirium — на главную">
        <LogoMark class="h-14 w-16" />
        <div>
          <p class="text-2xl font-light tracking-[0.28em]">DELIRIUM</p>
          <p class="text-xs text-stone">3D-атлас психиатрических препаратов</p>
        </div>
      </a>
      <SearchBar />
    </header>

    <main class="grid flex-1 gap-4 lg:grid-cols-[minmax(0,1.2fr)_minmax(380px,0.8fr)]">
      <section
        ref="stage"
        class="relative h-[62vh] min-h-[380px] overflow-hidden rounded-3xl border border-teal/60 bg-[radial-gradient(circle_at_50%_40%,#1f373c_0%,#0e1a1d_75%)] lg:h-[calc(100vh-130px)]"
        aria-label="3D-модель"
      >
        <ClientOnly>
          <MoleculeViewer :molecule="store.current?.molecule ?? null" :show-hydrogens="store.showHydrogens" :focus-element="store.focusElement" @hover="onHover" />
        </ClientOnly>

        <div v-if="store.current" class="pointer-events-none absolute left-4 top-4 right-4 flex items-start justify-between gap-3">
          <div class="pointer-events-auto">
            <ElementLegend />
          </div>
          <span class="rounded-full border border-teal/60 bg-ink/70 px-3 py-1 text-xs text-stone">
            {{ store.source === 'api' ? 'данные с сервера' : 'локальные данные' }}
          </span>
        </div>

        <div class="absolute bottom-4 left-4 right-4 flex items-end justify-between gap-3">
          <p class="max-w-[16rem] text-xs leading-snug text-stone">Вращайте мышью или пальцем, колёсиком меняйте масштаб, наведите на атом, чтобы узнать его роль.</p>
          <button
            type="button"
            class="rounded-full border border-teal/70 bg-ink/70 px-4 py-2 text-xs transition-colors hover:bg-teal/40"
            :aria-pressed="!store.showHydrogens"
            @click="store.showHydrogens = !store.showHydrogens"
          >
            {{ store.showHydrogens ? 'Скрыть водороды' : 'Показать водороды' }}
          </button>
        </div>

        <AtomTooltip v-if="store.hoveredCard" :card="store.hoveredCard" :x="hover.x" :y="hover.y" :width="bounds.w" :height="bounds.h" />

        <div v-if="store.loading" class="absolute inset-0 flex items-center justify-center bg-ink/50 text-sm text-stone" role="status">Строю молекулу…</div>
      </section>

      <aside class="scroll-thin rounded-3xl border border-teal/60 bg-deep/70 p-5 lg:h-[calc(100vh-130px)] lg:overflow-y-auto">
        <p v-if="store.error" class="mb-3 rounded-xl border border-mauve/50 bg-mauve/10 px-4 py-3 text-sm text-mauve" role="alert">{{ store.error }}</p>
        <DrugInfo v-if="store.current" :drug="store.current" />
        <div v-else-if="!store.error" class="py-10 text-sm text-stone">Введите название препарата в поиске, чтобы увидеть его молекулу и справку.</div>
      </aside>
    </main>
  </div>
</template>
