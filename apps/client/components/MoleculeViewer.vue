<script setup lang="ts">
import type { Molecule } from '~/types/drug';
import { MoleculeScene, type HoverEvent } from '~/utils/molecule-scene';

const props = defineProps<{ molecule: Molecule | null; showHydrogens: boolean; focusElement: string | null }>();
const emit = defineEmits<{ (e: 'hover', payload: HoverEvent): void }>();

const host = ref<HTMLDivElement | null>(null);
let scene: MoleculeScene | null = null;

onMounted(() => {
  if (!host.value) return;
  scene = new MoleculeScene(host.value, (e) => emit('hover', e));
  if (props.molecule) scene.setMolecule(props.molecule, props.showHydrogens, true);
  scene.setFocusElement(props.focusElement);
});

watch(() => props.molecule, (m) => {
  if (m) scene?.setMolecule(m, props.showHydrogens, true);
});
watch(() => props.showHydrogens, (v) => {
  if (props.molecule) scene?.setMolecule(props.molecule, v, false);
});
watch(() => props.focusElement, (el) => scene?.setFocusElement(el));

onBeforeUnmount(() => {
  scene?.dispose();
  scene = null;
});
</script>

<template>
  <div ref="host" class="h-full w-full" role="img" aria-label="Трёхмерная модель молекулы препарата, её можно вращать мышью" />
</template>
