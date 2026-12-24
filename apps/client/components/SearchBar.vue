<script setup lang="ts">
const store = useDrugStore();
const open = ref(false);
const active = ref(-1);
let timer: ReturnType<typeof setTimeout> | undefined;

function onInput(e: Event) {
  store.query = (e.target as HTMLInputElement).value;
  open.value = true;
  active.value = -1;
  clearTimeout(timer);
  timer = setTimeout(() => store.search(store.query), 180);
}

async function pick(slug: string) {
  open.value = false;
  await store.select(slug);
}

async function onKey(e: KeyboardEvent) {
  const n = store.suggestions.length;
  if (e.key === 'ArrowDown') {
    e.preventDefault();
    open.value = true;
    active.value = (active.value + 1) % Math.max(1, n);
  } else if (e.key === 'ArrowUp') {
    e.preventDefault();
    active.value = (active.value - 1 + n) % Math.max(1, n);
  } else if (e.key === 'Escape') {
    open.value = false;
  } else if (e.key === 'Enter') {
    e.preventDefault();
    if (active.value >= 0 && store.suggestions[active.value]) await pick(store.suggestions[active.value].slug);
    else {
      open.value = false;
      await store.submit();
    }
  }
}

onBeforeUnmount(() => clearTimeout(timer));
</script>

<template>
  <div class="relative w-full max-w-xl">
    <label for="drug-search" class="sr-only">Название препарата</label>
    <div class="flex items-center gap-3 rounded-2xl border border-teal bg-deep/80 px-4 py-3 shadow-[0_0_0_1px_rgba(137,150,172,0.08)] focus-within:border-teal-light">
      <svg class="h-5 w-5 shrink-0 text-iris" viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
        <circle cx="9" cy="9" r="6" />
        <path d="M14 14l4 4" stroke-linecap="round" />
      </svg>
      <input
        id="drug-search"
        :value="store.query"
        type="search"
        autocomplete="off"
        placeholder="Введите препарат: галоперидол, Zoloft, diazepam"
        class="w-full bg-transparent text-[15px] text-fog placeholder:text-stone/70 focus:outline-none"
        role="combobox"
        :aria-expanded="open"
        aria-controls="drug-suggestions"
        @input="onInput"
        @focus="open = true"
        @blur="open = false"
        @keydown="onKey"
      />
    </div>
    <ul
      v-if="open && store.suggestions.length"
      id="drug-suggestions"
      role="listbox"
      class="absolute z-30 mt-2 w-full overflow-hidden rounded-2xl border border-teal bg-panel shadow-xl"
    >
      <li
        v-for="(item, i) in store.suggestions"
        :key="item.slug"
        role="option"
        :aria-selected="i === active"
        class="flex cursor-pointer items-baseline justify-between gap-4 px-4 py-2.5 text-sm"
        :class="i === active ? 'bg-teal/40' : 'hover:bg-teal/25'"
        @mousedown.prevent="pick(item.slug)"
      >
        <span class="text-fog">{{ item.name }} <span class="text-stone">{{ item.nameLat }}</span></span>
        <span class="shrink-0 text-xs text-iris">{{ item.formula }}</span>
      </li>
    </ul>
  </div>
</template>
