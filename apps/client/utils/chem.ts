import type { AtomTuple } from '../types/drug';

export const ATOMIC_MASS: Record<string, number> = { H: 1.008, C: 12.011, N: 14.007, O: 15.999, F: 18.998, S: 32.06, Cl: 35.45, Br: 79.904, Li: 6.94, P: 30.974 };

export const ATOM_COLOR: Record<string, string> = {
  C: '#A4A4A3',
  H: '#C0B7BD',
  N: '#8996AC',
  O: '#D9A5A8',
  F: '#79A3AB',
  Cl: '#ADBCB2',
  S: '#E3D8A8',
  Br: '#B25252',
  Li: '#9C8FB6',
};
export const DEFAULT_COLOR = '#e8eeea';

export const ATOM_RADIUS: Record<string, number> = { H: 0.26, C: 0.46, N: 0.44, O: 0.42, F: 0.38, Cl: 0.56, S: 0.58, Br: 0.6, Li: 0.58 };
export const DEFAULT_RADIUS = 0.45;

export interface ElementStat {
  symbol: string;
  count: number;
  mass: number;
  share: number;
}

export function elementStats(atoms: AtomTuple[]): ElementStat[] {
  const counts = new Map<string, number>();
  for (const [symbol] of atoms) counts.set(symbol, (counts.get(symbol) ?? 0) + 1);
  const total = [...counts].reduce((sum, [s, n]) => sum + n * (ATOMIC_MASS[s] ?? 0), 0);
  return [...counts]
    .map(([symbol, count]) => {
      const mass = count * (ATOMIC_MASS[symbol] ?? 0);
      return { symbol, count, mass, share: total ? mass / total : 0 };
    })
    .sort((a, b) => b.count - a.count);
}

export function normalizeText(value: string): string {
  return value.trim().toLowerCase().replace(/ё/g, 'е');
}

export function searchDrugs<T extends { name: string; nameLat: string; aliases: string[] }>(list: T[], query: string, limit = 8): T[] {
  const term = normalizeText(query);
  if (!term) return list.slice(0, limit);
  const starts: T[] = [];
  const contains: T[] = [];
  for (const item of list) {
    const names = [item.name, item.nameLat, ...item.aliases].map(normalizeText);
    if (names.some((n) => n.startsWith(term))) starts.push(item);
    else if (names.some((n) => n.includes(term))) contains.push(item);
  }
  return [...starts, ...contains].slice(0, limit);
}
