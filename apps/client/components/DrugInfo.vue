<script setup lang="ts">
import type { DrugDetail } from '~/types/drug';

defineProps<{ drug: DrugDetail }>();
</script>

<template>
  <article class="space-y-1">
    <header class="pb-3">
      <h1 class="text-3xl font-light tracking-tight">{{ drug.name }}</h1>
      <p class="mt-1 text-sm text-stone">{{ drug.nameLat }} · {{ drug.formula }} · {{ drug.molarMass.toFixed(2).replace('.', ',') }} г/моль</p>
      <p class="mt-3 font-serif text-[16px] leading-relaxed text-fog/90">{{ drug.drugClass }}</p>
      <p v-if="drug.aliases.length" class="mt-2 text-xs text-iris">Торговые названия: {{ drug.aliases.join(', ') }}</p>
    </header>

    <InfoSection title="Действующее вещество и механизм" open>
      <p><strong class="font-semibold text-sage">{{ drug.activeSubstance }}.</strong> {{ drug.mechanism }}</p>
    </InfoSection>

    <InfoSection title="При каких заболеваниях назначают" open>
      <div class="overflow-x-auto">
        <table class="w-full min-w-[360px] border-collapse text-left text-[14px]">
          <thead class="text-xs text-stone">
            <tr>
              <th class="pb-1.5 pr-3 font-normal">Состояние</th>
              <th class="pb-1.5 pr-3 font-normal">МКБ-10</th>
              <th class="pb-1.5 font-normal">МКБ-11</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="i in drug.indications" :key="i.condition" class="border-t border-teal/30 align-top">
              <td class="py-1.5 pr-3">{{ i.condition }}</td>
              <td class="py-1.5 pr-3 font-sans text-teal-light">{{ i.icd10 }}</td>
              <td class="py-1.5 font-sans text-teal-light">{{ i.icd11 }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <p class="mt-2 text-xs text-stone">Типичная доза: {{ drug.typicalDose }}. Максимум в сутки: {{ drug.maxDailyMg }} мг.</p>
    </InfoSection>

    <InfoSection title="Влияние на органы">
      <ul class="space-y-1.5">
        <li v-for="o in drug.organEffects" :key="o.organ"><strong class="font-semibold text-sage">{{ o.organ }}:</strong> {{ o.effect }}</li>
      </ul>
    </InfoSection>

    <InfoSection title="С чем нельзя совмещать">
      <ul class="list-disc space-y-1 pl-5 marker:text-teal-light">
        <li v-for="x in drug.incompatibilities" :key="x">{{ x }}</li>
      </ul>
    </InfoSection>

    <InfoSection title="Как усваивается">
      <p>{{ drug.absorption }}</p>
    </InfoSection>

    <InfoSection title="Как принимать">
      <p>{{ drug.howToTake }}</p>
    </InfoSection>

    <InfoSection title="Предостережения">
      <ul class="list-disc space-y-1 pl-5 marker:text-mauve">
        <li v-for="x in drug.warnings" :key="x">{{ x }}</li>
      </ul>
    </InfoSection>

    <InfoSection title="Противопоказания">
      <ul class="list-disc space-y-1 pl-5 marker:text-mauve">
        <li v-for="x in drug.contraindications" :key="x">{{ x }}</li>
      </ul>
    </InfoSection>

    <InfoSection title="Аналоги">
      <ul class="flex flex-wrap gap-2">
        <li v-for="a in drug.analogs" :key="a" class="rounded-full border border-teal/60 px-3 py-1 font-sans text-[13px] text-fog/90">{{ a }}</li>
      </ul>
    </InfoSection>

    <p class="pt-4 font-serif text-[13px] leading-relaxed text-stone">
      Справочная информация, не заменяет консультацию врача. Дозы и схемы приёма подбирает только специалист, коды МКБ стоит сверять с актуальными классификаторами.
    </p>
  </article>
</template>
