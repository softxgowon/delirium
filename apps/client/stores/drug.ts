import { defineStore } from 'pinia';
import type { AtomCard, DrugDetail, DrugSummary, ElementInfo } from '~/types/drug';
import { elementStats } from '~/utils/chem';
import type { DataSource } from '~/composables/useDrugApi';

export const useDrugStore = defineStore('drug', () => {
  const api = useDrugApi();

  const query = ref('');
  const suggestions = ref<DrugSummary[]>([]);
  const catalog = ref<DrugSummary[]>([]);
  const current = shallowRef<DrugDetail | null>(null);
  const elements = ref<Record<string, ElementInfo>>({});
  const hoveredAtom = ref<number | null>(null);
  const focusElement = ref<string | null>(null);
  const showHydrogens = ref(true);
  const loading = ref(false);
  const error = ref<string | null>(null);
  const source = ref<DataSource>('static');

  const stats = computed(() => (current.value ? elementStats(current.value.molecule.atoms) : []));

  const hoveredSymbol = computed(() => {
    const drug = current.value;
    return drug && hoveredAtom.value !== null ? drug.molecule.atoms[hoveredAtom.value]?.[0] ?? null : null;
  });

  const hoveredCard = computed<AtomCard | null>(() => {
    const symbol = hoveredSymbol.value;
    const drug = current.value;
    if (!symbol || !drug) return null;
    const info = elements.value[symbol];
    const stat = stats.value.find((s) => s.symbol === symbol);
    const mg = (stat?.share ?? 0) * drug.maxDailyMg;
    return {
      symbol,
      name: info?.name ?? symbol,
      count: stat?.count ?? 0,
      sharePercent: ((stat?.share ?? 0) * 100).toFixed(1).replace('.', ','),
      mgInMaxDose: mg >= 100 ? mg.toFixed(0) : mg.toFixed(1).replace('.', ','),
      role: info?.role ?? 'Описание элемента пока не добавлено.',
      drugNote: drug.elementNotes?.[symbol] ?? null,
      bodyEffect: info?.bodyEffect ?? '',
      dailyIntake: info?.dailyIntake ?? '',
      facts: info?.facts ?? [],
    };
  });

  async function bootstrap() {
    elements.value = await api.getElements();
    const { items, source: src } = await api.search('');
    catalog.value = items;
    suggestions.value = items;
    source.value = src;
    if (items[0]) await select(items[0].slug);
  }

  async function search(value: string) {
    try {
      const { items, source: src } = await api.search(value);
      suggestions.value = items;
      source.value = src;
    } catch {
      suggestions.value = [];
    }
  }

  async function select(slug: string) {
    loading.value = true;
    error.value = null;
    try {
      const { drug, source: src } = await api.getDrug(slug);
      current.value = drug;
      source.value = src;
      query.value = drug.name;
      hoveredAtom.value = null;
      focusElement.value = null;
    } catch {
      error.value = 'Не удалось загрузить препарат. Проверьте название и попробуйте ещё раз.';
    } finally {
      loading.value = false;
    }
  }

  async function submit() {
    await search(query.value);
    if (suggestions.value[0]) await select(suggestions.value[0].slug);
    else error.value = `Препарат «${query.value}» не найден. Попробуйте русское, латинское или торговое название.`;
  }

  return { query, suggestions, catalog, current, elements, hoveredAtom, focusElement, showHydrogens, loading, error, source, stats, hoveredSymbol, hoveredCard, bootstrap, search, select, submit };
});
