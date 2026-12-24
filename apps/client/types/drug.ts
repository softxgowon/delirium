export type AtomTuple = [string, number, number, number];
export type BondTuple = [number, number, number];

export interface Molecule {
  atoms: AtomTuple[];
  bonds: BondTuple[];
}

export interface DrugSummary {
  slug: string;
  name: string;
  nameLat: string;
  aliases: string[];
  formula: string;
  drugClass: string;
}

export interface Indication {
  condition: string;
  icd10: string;
  icd11: string;
}

export interface OrganEffect {
  organ: string;
  effect: string;
}

export interface DrugDetail extends DrugSummary {
  molarMass: number;
  maxDailyMg: number;
  typicalDose: string;
  activeSubstance: string;
  mechanism: string;
  analogs: string[];
  organEffects: OrganEffect[];
  incompatibilities: string[];
  absorption: string;
  howToTake: string;
  indications: Indication[];
  warnings: string[];
  contraindications: string[];
  elementNotes: Record<string, string>;
  molecule: Molecule;
}

export interface ElementInfo {
  name: string;
  role: string;
  bodyEffect: string;
  dailyIntake: string;
  facts: string[];
}

export interface Dataset {
  elements: Record<string, ElementInfo>;
  drugs: DrugDetail[];
}

export interface AtomCard {
  symbol: string;
  name: string;
  count: number;
  sharePercent: string;
  mgInMaxDose: string;
  role: string;
  drugNote: string | null;
  bodyEffect: string;
  dailyIntake: string;
  facts: string[];
}
