import { describe, expect, it } from 'vitest';
import { elementStats, normalizeText, searchDrugs } from '../utils/chem';
import type { AtomTuple } from '../types/drug';

describe('elementStats', () => {
  const water: AtomTuple[] = [['O', 0, 0, 0], ['H', 1, 0, 0], ['H', -1, 0, 0]];

  it('считает атомы и сортирует по количеству', () => {
    expect(elementStats(water).map((s) => [s.symbol, s.count])).toEqual([['H', 2], ['O', 1]]);
  });

  it('массовые доли в сумме дают единицу', () => {
    expect(elementStats(water).reduce((sum, s) => sum + s.share, 0)).toBeCloseTo(1, 10);
  });

  it('доля кислорода в воде около 88,8%', () => {
    expect(elementStats(water).find((s) => s.symbol === 'O')?.share).toBeCloseTo(0.888, 2);
  });
});

describe('searchDrugs', () => {
  const list = [
    { name: 'Галоперидол', nameLat: 'Haloperidol', aliases: ['Haldol'] },
    { name: 'Сертралин', nameLat: 'Sertraline', aliases: ['Золофт'] },
  ];

  it('нормализует ё и регистр', () => {
    expect(normalizeText('  ЁЖ ')).toBe('еж');
  });

  it('находит по торговому названию', () => {
    expect(searchDrugs(list, 'золофт')[0].name).toBe('Сертралин');
    expect(searchDrugs(list, 'haldol')[0].name).toBe('Галоперидол');
  });

  it('находит по части латинского названия', () => {
    expect(searchDrugs(list, 'peridol')[0].name).toBe('Галоперидол');
  });

  it('ставит совпадения с начала названия первыми', () => {
    const items = [
      { name: 'Альфа', nameLat: 'Beta', aliases: [] },
      { name: 'Бета', nameLat: 'Alpha', aliases: [] },
    ];
    expect(searchDrugs(items, 'бет')[0].name).toBe('Бета');
  });

  it('пустой запрос возвращает начало списка', () => {
    expect(searchDrugs(list, '', 1)).toHaveLength(1);
  });
});
