import * as THREE from 'three';
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js';
import type { Molecule } from '../types/drug';
import { ATOM_COLOR, ATOM_RADIUS, DEFAULT_COLOR, DEFAULT_RADIUS } from './chem';

export interface HoverEvent {
  atomIndex: number | null;
  x: number;
  y: number;
}

const BOND_COLOR = '#8a9a9f';
const BOND_RADIUS = 0.075;

export class MoleculeScene {
  private readonly renderer: THREE.WebGLRenderer;
  private readonly scene = new THREE.Scene();
  private readonly camera = new THREE.PerspectiveCamera(38, 1, 0.1, 300);
  private readonly controls: OrbitControls;
  private readonly group = new THREE.Group();
  private readonly raycaster = new THREE.Raycaster();
  private readonly pointer = new THREE.Vector2(2, 2);
  private readonly observer: ResizeObserver;
  private readonly sphereGeo = new THREE.SphereGeometry(1, 28, 20);
  private readonly cylinderGeo = new THREE.CylinderGeometry(1, 1, 1, 10, 1, true);
  private readonly atomMaterial = new THREE.MeshStandardMaterial({ roughness: 0.32, metalness: 0.08 });
  private readonly bondMaterial = new THREE.MeshStandardMaterial({ color: BOND_COLOR, roughness: 0.5, metalness: 0.05 });
  private readonly reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  private atomMesh: THREE.InstancedMesh | null = null;
  private bondMesh: THREE.InstancedMesh | null = null;
  private molecule: Molecule | null = null;
  private visible: number[] = [];
  private center = new THREE.Vector3();
  private hovered: number | null = null;
  private focus: string | null = null;
  private pointerDirty = false;
  private localX = 0;
  private localY = 0;
  private frame = 0;
  private bornAt = 0;
  private disposed = false;

  constructor(private readonly host: HTMLElement, private readonly onHover: (e: HoverEvent) => void) {
    this.renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true, powerPreference: 'high-performance' });
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
    this.renderer.domElement.style.cssText = 'display:block;width:100%;height:100%;touch-action:none;';
    host.appendChild(this.renderer.domElement);

    this.camera.position.set(0, 0, 20);
    this.controls = new OrbitControls(this.camera, this.renderer.domElement);
    this.controls.enableDamping = true;
    this.controls.dampingFactor = 0.08;
    this.controls.enablePan = false;
    this.controls.autoRotate = !this.reducedMotion;
    this.controls.autoRotateSpeed = 1.4;

    this.scene.add(new THREE.HemisphereLight(0xe8eeea, 0x1a2e32, 1.1));
    const key = new THREE.DirectionalLight(0xffffff, 2.2);
    key.position.set(6, 8, 10);
    const rim = new THREE.PointLight(0x79a3ab, 90, 60);
    rim.position.set(-9, -4, -8);
    this.scene.add(key, rim, this.group);

    const canvas = this.renderer.domElement;
    canvas.addEventListener('pointermove', this.handleMove);
    canvas.addEventListener('pointerleave', this.handleLeave);
    this.observer = new ResizeObserver(() => this.resize());
    this.observer.observe(host);
    this.resize();
    this.loop();
  }

  setMolecule(molecule: Molecule, showHydrogens: boolean, resetCamera = true) {
    this.clear();
    this.molecule = molecule;
    this.visible = [];
    const slotOf = new Map<number, number>();
    molecule.atoms.forEach(([el], i) => {
      if (showHydrogens || el !== 'H') {
        slotOf.set(i, this.visible.length);
        this.visible.push(i);
      }
    });

    this.center.set(0, 0, 0);
    for (const i of this.visible) this.center.add(this.position(i));
    this.center.divideScalar(Math.max(1, this.visible.length));

    this.atomMesh = new THREE.InstancedMesh(this.sphereGeo, this.atomMaterial, this.visible.length);
    this.visible.forEach((_, slot) => this.writeAtom(slot, 1));
    this.refreshColors();
    this.group.add(this.atomMesh);

    this.buildBonds(slotOf);

    if (resetCamera) {
      this.fitCamera();
      this.bornAt = performance.now();
    }
  }

  setFocusElement(symbol: string | null) {
    this.focus = symbol;
    this.refreshColors();
  }

  dispose() {
    this.disposed = true;
    cancelAnimationFrame(this.frame);
    this.observer.disconnect();
    const canvas = this.renderer.domElement;
    canvas.removeEventListener('pointermove', this.handleMove);
    canvas.removeEventListener('pointerleave', this.handleLeave);
    this.clear();
    this.controls.dispose();
    this.sphereGeo.dispose();
    this.cylinderGeo.dispose();
    this.atomMaterial.dispose();
    this.bondMaterial.dispose();
    this.renderer.dispose();
    canvas.remove();
  }

  private position(atomIndex: number): THREE.Vector3 {
    const [, x, y, z] = this.molecule!.atoms[atomIndex];
    return new THREE.Vector3(x, y, z);
  }

  private radius(symbol: string): number {
    return ATOM_RADIUS[symbol] ?? DEFAULT_RADIUS;
  }

  private writeAtom(slot: number, scaleMul: number) {
    const idx = this.visible[slot];
    const r = this.radius(this.molecule!.atoms[idx][0]) * scaleMul;
    const m = new THREE.Matrix4().compose(this.position(idx).sub(this.center), new THREE.Quaternion(), new THREE.Vector3(r, r, r));
    this.atomMesh!.setMatrixAt(slot, m);
  }

  private refreshColors() {
    if (!this.atomMesh || !this.molecule) return;
    const color = new THREE.Color();
    const white = new THREE.Color('#ffffff');
    this.visible.forEach((idx, slot) => {
      const symbol = this.molecule!.atoms[idx][0];
      color.set(ATOM_COLOR[symbol] ?? DEFAULT_COLOR);
      if (this.focus) {
        if (symbol === this.focus) color.lerp(white, 0.18);
        else color.multiplyScalar(0.3);
      }
      if (idx === this.hovered) color.lerp(white, 0.4);
      this.atomMesh!.setColorAt(slot, color);
    });
    if (this.atomMesh.instanceColor) this.atomMesh.instanceColor.needsUpdate = true;
  }

  private buildBonds(slotOf: Map<number, number>) {
    const bonds = this.molecule!.bonds.filter(([a, b]) => slotOf.has(a) && slotOf.has(b));
    const total = bonds.reduce((sum, [, , order]) => sum + Math.max(1, Math.min(3, order)), 0);
    this.bondMesh = new THREE.InstancedMesh(this.cylinderGeo, this.bondMaterial, total);

    const up = new THREE.Vector3(0, 1, 0);
    const quat = new THREE.Quaternion();
    const matrix = new THREE.Matrix4();
    let n = 0;
    for (const [a, b, order] of bonds) {
      const pa = this.position(a).sub(this.center);
      const pb = this.position(b).sub(this.center);
      const dir = pb.clone().sub(pa);
      const length = dir.length();
      dir.normalize();
      const mid = pa.clone().add(pb).multiplyScalar(0.5);
      const perp = new THREE.Vector3().crossVectors(dir, Math.abs(dir.y) < 0.9 ? up : new THREE.Vector3(1, 0, 0)).normalize();
      const offsets = order >= 3 ? [-0.2, 0, 0.2] : order === 2 ? [-0.12, 0.12] : [0];
      quat.setFromUnitVectors(up, dir);
      for (const off of offsets) {
        matrix.compose(mid.clone().addScaledVector(perp, off), quat, new THREE.Vector3(BOND_RADIUS, length, BOND_RADIUS));
        this.bondMesh.setMatrixAt(n++, matrix);
      }
    }
    this.group.add(this.bondMesh);
  }

  private fitCamera() {
    let radius = 1;
    for (const i of this.visible) radius = Math.max(radius, this.position(i).sub(this.center).length());
    radius += 1.2;
    const aspect = this.camera.aspect || 1;
    const distance = (radius / Math.tan(THREE.MathUtils.degToRad(this.camera.fov / 2))) / Math.min(1, aspect) * 1.02;
    this.camera.position.set(0, 0, distance);
    this.controls.target.set(0, 0, 0);
    this.controls.minDistance = distance * 0.35;
    this.controls.maxDistance = distance * 2.2;
    this.controls.update();
  }

  private clear() {
    for (const mesh of [this.atomMesh, this.bondMesh]) {
      if (!mesh) continue;
      this.group.remove(mesh);
      mesh.dispose();
    }
    this.atomMesh = null;
    this.bondMesh = null;
    this.hovered = null;
  }

  private resize() {
    const w = this.host.clientWidth;
    const h = this.host.clientHeight;
    if (!w || !h) return;
    this.renderer.setSize(w, h, false);
    this.camera.aspect = w / h;
    this.camera.updateProjectionMatrix();
  }

  private handleMove = (e: PointerEvent) => {
    const rect = this.renderer.domElement.getBoundingClientRect();
    this.localX = e.clientX - rect.left;
    this.localY = e.clientY - rect.top;
    this.pointer.set((this.localX / rect.width) * 2 - 1, -(this.localY / rect.height) * 2 + 1);
    if (e.buttons) this.pointer.set(2, 2);
    this.pointerDirty = true;
  };

  private handleLeave = () => {
    this.pointer.set(2, 2);
    this.pointerDirty = true;
  };

  private pick() {
    if (!this.atomMesh) return;
    this.raycaster.setFromCamera(this.pointer, this.camera);
    const hit = this.raycaster.intersectObject(this.atomMesh, false)[0];
    const next = hit?.instanceId !== undefined ? this.visible[hit.instanceId] : null;
    if (next !== this.hovered) this.setHovered(next);
    this.onHover({ atomIndex: this.hovered, x: this.localX, y: this.localY });
  }

  private setHovered(next: number | null) {
    const prev = this.hovered;
    this.hovered = next;
    if (this.atomMesh) {
      if (prev !== null) this.writeAtom(this.visible.indexOf(prev), 1);
      if (next !== null) this.writeAtom(this.visible.indexOf(next), 1.3);
      this.atomMesh.instanceMatrix.needsUpdate = true;
    }
    this.refreshColors();
  }

  private loop = () => {
    if (this.disposed) return;
    this.frame = requestAnimationFrame(this.loop);
    const t = Math.min(1, (performance.now() - this.bornAt) / 1100);
    const c1 = 1.70158;
    const c3 = c1 + 1;
    const scale = this.reducedMotion ? 1 : 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
    this.group.scale.setScalar(Math.max(0.001, scale));
    this.group.rotation.y = this.reducedMotion ? 0 : (1 - t) * Math.PI * 0.8;

    this.controls.autoRotate = !this.reducedMotion && this.hovered === null;
    this.controls.update();
    if (this.pointerDirty) {
      this.pointerDirty = false;
      this.pick();
    }
    this.renderer.render(this.scene, this.camera);
  };
}
