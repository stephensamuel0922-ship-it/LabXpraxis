// ADD THIS FILE: src/components/ThreeViewport.tsx
// Low-poly only: no shadows, no .glb, no textures, shared geometries, capped pixel ratio.
import { Component, ReactNode, useMemo, useRef } from 'react';
import { Canvas, useFrame } from '@react-three/fiber';
import { OrbitControls, Html } from '@react-three/drei';
import * as THREE from 'three';

export type SceneSpec =
  | { kind: 'microscope'; focus?: number }
  | { kind: 'gram'; stage: 0 | 1 | 2 | 3 | 4 }
  | { kind: 'blood' }
  | { kind: 'bloodgroup'; stage: 0 | 1 | 2 | 3; pattern?: { A: boolean; B: boolean; D: boolean } }
  | { kind: 'malaria'; stage: 0 | 1 | 2 | 3 | 4 }
  | { kind: 'parasite' };

/** Maps your existing experiment ids/names to a scene. Edit the regexes to match your ids. */
export function resolveScene(id: string): SceneSpec {
  const s = id.toLowerCase();
  if (/malaria|plasmod|giemsa/.test(s)) return { kind: 'malaria', stage: 4 };
  if (/parasit|helminth|ova|stool|schisto|filaria|trypano|leish|worm/.test(s)) return { kind: 'parasite' };
  if (/gram|bacteri|culture|coccus|cocci|bacill|stain|widal|stap|strep|salmon|e-?coli/.test(s)) return { kind: 'gram', stage: 4 };
  if (/group|abo|rhesus|cross-?match/.test(s)) return { kind: 'bloodgroup', stage: 3 };
  if (/blood|rbc|wbc|hemat|haemat|esr|pcv|film|count|platelet/.test(s)) return { kind: 'blood' };
  return { kind: 'microscope' };
}

// ---------- shared geometries (created once) ----------
const SPHERE = new THREE.SphereGeometry(1, 10, 8);
const CAPSULE = new THREE.CapsuleGeometry(0.22, 0.7, 2, 6);
const TORUS = new THREE.TorusGeometry(0.3, 0.07, 6, 12);
const BANANA = new THREE.TorusGeometry(0.75, 0.2, 6, 12, Math.PI * 1.1);
const CYL = new THREE.CylinderGeometry(1, 1, 1, 12);
const BOX = new THREE.BoxGeometry(1, 1, 1);

function rng(seed: number) {
  return () => {
    seed |= 0; seed = (seed + 0x6d2b79f5) | 0;
    let t = Math.imul(seed ^ (seed >>> 15), 1 | seed);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}
type V3 = [number, number, number];

/** Mesh that smoothly fades to its target colour (this is the Gram stain colour change). */
function Cell({ position, scale = [1, 1, 1], rotation = [0, 0, 0], color, geometry = SPHERE, spin = 0 }: {
  position: V3; scale?: V3 | number; rotation?: V3; color: string; geometry?: THREE.BufferGeometry; spin?: number;
}) {
  const ref = useRef<THREE.Mesh>(null!);
  const target = useMemo(() => new THREE.Color(), []);
  useFrame((_, dt) => {
    target.set(color);
    (ref.current.material as THREE.MeshStandardMaterial).color.lerp(target, Math.min(1, dt * 3));
    if (spin) ref.current.rotation.z += dt * spin;
  });
  return (
    <mesh ref={ref} geometry={geometry} position={position} rotation={rotation}
      scale={typeof scale === 'number' ? [scale, scale, scale] : scale}>
      <meshStandardMaterial color={color} flatShading />
    </mesh>
  );
}

function Field({ color = '#f3e9f0' }: { color?: string }) {
  return (
    <mesh position={[0, 0, -1]}>
      <circleGeometry args={[4.6, 32]} />
      <meshBasicMaterial color={color} />
    </mesh>
  );
}

// ---------- GRAM STAIN ----------
const GRAM_COLORS = [
  { pos: '#d8d3c4', neg: '#d8d3c4' }, // 0 fixed smear, unstained
  { pos: '#6a2fa0', neg: '#6a2fa0' }, // 1 crystal violet
  { pos: '#3b1a6e', neg: '#3b1a6e' }, // 2 Gram's iodine (CV-iodine complex)
  { pos: '#3b1a6e', neg: '#ece8dc' }, // 3 decolorised (alcohol/acetone)
  { pos: '#3b1a6e', neg: '#e5457a' }, // 4 safranin counterstain
];
function GramScene({ stage }: { stage: number }) {
  const c = GRAM_COLORS[stage];
  const { cocci, rods } = useMemo(() => {
    const r = rng(7);
    const cocci: V3[] = []; const rods: { p: V3; rot: number }[] = [];
    for (let k = 0; k < 3; k++) { // 3 grape-like clusters (Staphylococcus)
      const cx = -2.3 + k * 0.4 - (k === 2 ? 0.6 : 0), cy = 1.6 - k * 1.7;
      for (let i = 0; i < 6; i++) cocci.push([cx + (r() - 0.5) * 1.3, cy + (r() - 0.5) * 1.1, 0]);
    }
    for (let i = 0; i < 12; i++) rods.push({ p: [0.8 + r() * 2.6, (r() - 0.5) * 5, 0], rot: r() * Math.PI });
    return { cocci, rods };
  }, []);
  return (
    <>
      <Field />
      {cocci.map((p, i) => <Cell key={'c' + i} position={p} scale={0.3} color={c.pos} />)}
      {rods.map((o, i) => <Cell key={'r' + i} position={o.p} rotation={[0, 0, o.rot]} color={c.neg} geometry={CAPSULE} />)}
    </>
  );
}

// ---------- BLOOD / MALARIA FIELD ----------
function useRbcGrid(seed: number) {
  return useMemo(() => {
    const r = rng(seed); const out: V3[] = [];
    for (let row = 0; row < 5; row++) for (let col = 0; col < 6; col++)
      out.push([-3.4 + col * 1.3 + (row % 2) * 0.65 + (r() - 0.5) * 0.2, -2.4 + row * 1.2 + (r() - 0.5) * 0.2, 0]);
    return out.filter(([x, y]) => x * x + y * y < 17);
  }, [seed]);
}
function Pulse({ position, children }: { position: V3; children: ReactNode }) {
  const g = useRef<THREE.Group>(null!);
  useFrame(({ clock }) => { g.current.scale.setScalar(1 + Math.sin(clock.elapsedTime * 2 + position[0]) * 0.06); });
  return <group ref={g} position={position}>{children}</group>;
}
function BloodScene() {
  const grid = useRbcGrid(3);
  return (
    <>
      <Field color="#f6dede" />
      {grid.map((p, i) => <Cell key={i} position={p} scale={[0.55, 0.55, 0.18]} color="#c0392b" />)}
      <Cell position={[0.6, 0.6, 0.1]} scale={0.95} color="#5b3a9e" />
      {[0, 1, 2].map(i => <Cell key={'l' + i} position={[0.2 + i * 0.5, 0.35 + (i % 2) * 0.6, 0.5]} scale={0.38} color="#4c2f87" />)}
      {[[-1.5, 1.2], [2.2, -1.1], [-2.3, -0.4], [1.1, -2.0]].map(([x, y], i) =>
        <Cell key={'p' + i} position={[x, y, 0.1]} scale={0.14} color="#b79ad6" />)}
    </>
  );
}
function MalariaScene({ stage }: { stage: number }) {
  const grid = useRbcGrid(11);
  const rbc = stage === 0 ? '#efe3d6' : stage === 1 ? '#e6dccd' : '#e8a3b8'; // Giemsa from stage 2
  const ringIdx = [3, 8, 14, 19, 23];
  return (
    <>
      <Field color={stage >= 2 ? '#f4eef7' : '#f7f1e8'} />
      {grid.map((p, i) => <Cell key={i} position={p} scale={[0.55, 0.55, 0.18]} color={rbc} />)}
      {stage >= 2 && <Cell position={[2.4, 1.6, 0.1]} scale={0.9} color="#6b3fa0" />}
      {stage >= 3 && ringIdx.map(i => grid[i] && (
        <Pulse key={i} position={[grid[i][0], grid[i][1], 0.25]}>
          <mesh geometry={TORUS}><meshStandardMaterial color="#3a56d4" flatShading /></mesh>
          <mesh geometry={SPHERE} position={[0.3, 0, 0]} scale={0.09}><meshStandardMaterial color="#c0172b" /></mesh>
        </Pulse>
      ))}
      {stage >= 4 && (
        <group position={[-1.3, 0.2, 0.3]} rotation={[0, 0, 0.5]}>
          <mesh geometry={BANANA}><meshStandardMaterial color="#7a4fa8" flatShading /></mesh>
          {[0.2, 0.7, 1.2].map(a => <mesh key={a} geometry={SPHERE} scale={0.07}
            position={[Math.cos(a) * 0.75, Math.sin(a) * 0.75, 0.2]}><meshStandardMaterial color="#6b4a1f" /></mesh>)}
        </group>
      )}
    </>
  );
}

// ---------- GENERIC PARASITES (animated) ----------
function ParasiteScene() {
  const segs = useRef<THREE.Group>(null!);
  useFrame(({ clock }) => {
    segs.current.children.forEach((m, i) => { m.position.y = Math.sin(clock.elapsedTime * 3 - i * 0.5) * 0.5; });
  });
  return (
    <>
      <Field color="#f2efe2" />
      <group ref={segs}>
        {Array.from({ length: 14 }, (_, i) => (
          <mesh key={i} geometry={SPHERE} position={[-3 + i * 0.45, 0, 0]} scale={0.3 - i * 0.008}>
            <meshStandardMaterial color="#d9a066" flatShading />
          </mesh>
        ))}
      </group>
      {[[-2, -2.3], [0.3, -2.6], [2.2, -2.1]].map(([x, y], i) => (
        <Pulse key={i} position={[x, y, 0]}>
          <mesh geometry={SPHERE} scale={[0.7, 0.45, 0.45]}><meshStandardMaterial color="#c8a35a" flatShading /></mesh>
        </Pulse>
      ))}
      <Pulse position={[2.4, 2.2, 0]}>
        <mesh geometry={TORUS} scale={1.4}><meshStandardMaterial color="#3a56d4" flatShading /></mesh>
      </Pulse>
    </>
  );
}

// ---------- BLOOD GROUPING (slide with 3 drops) ----------
function Label({ position, text }: { position: V3; text: string }) {
  return <Html position={position} center distanceFactor={9} zIndexRange={[5, 0]}>
    <span style={{ font: '600 12px system-ui', color: '#0f172a', background: '#ffffffcc', padding: '1px 6px', borderRadius: 6, whiteSpace: 'nowrap' }}>{text}</span>
  </Html>;
}
function BloodGroupScene({ stage, pattern = { A: true, B: false, D: true } }: { stage: number; pattern?: { A: boolean; B: boolean; D: boolean } }) {
  const drops = [
    { k: 'A' as const, x: -2.1, reagent: '#3b82f6', name: 'Anti-A' },
    { k: 'B' as const, x: 0, reagent: '#facc15', name: 'Anti-B' },
    { k: 'D' as const, x: 2.1, reagent: '#e2e8f0', name: 'Anti-D' },
  ];
  const clumps = useMemo(() => {
    const r = rng(5);
    return Array.from({ length: 9 }, () => [(r() - 0.5) * 0.9, (r() - 0.5) * 0.6] as [number, number]);
  }, []);
  return (
    <group>
      <mesh geometry={BOX} scale={[6.6, 0.12, 2.6]}><meshStandardMaterial color="#cfe8ef" /></mesh>
      {drops.map(d => (
        <group key={d.k} position={[d.x, 0.1, 0]}>
          {stage >= 1 && stage < 3 && <mesh geometry={CYL} scale={[0.65, 0.08, 0.65]}><meshStandardMaterial color="#b3261e" flatShading /></mesh>}
          {stage === 2 && <Cell position={[0, 0.7, 0]} scale={0.22} color={d.reagent} />}
          {stage === 3 && (pattern[d.k]
            ? clumps.map((c, i) => <Cell key={i} position={[c[0], 0.1, c[1]]} scale={0.17} color="#8e1c16" />)
            : <mesh geometry={CYL} scale={[0.65, 0.08, 0.65]}><meshStandardMaterial color="#d0453b" flatShading /></mesh>)}
          {stage >= 1 && <Label position={[0, -0.1, 1.5]} text={stage === 3 ? `${d.name}: ${pattern[d.k] ? 'agglutination' : 'no clumping'}` : d.name} />}
        </group>
      ))}
    </group>
  );
}

// ---------- MICROSCOPE ----------
function Part({ geo, pos, scale, color }: { geo: THREE.BufferGeometry; pos: V3; scale: V3; color: string }) {
  return <mesh geometry={geo} position={pos} scale={scale}><meshStandardMaterial color={color} flatShading /></mesh>;
}
function Microscope({ focus = 0 }: { focus?: number }) {
  const head = useRef<THREE.Group>(null!);
  useFrame((_, dt) => { head.current.position.y += (focus * 0.25 - head.current.position.y) * Math.min(1, dt * 4); });
  return (
    <group position={[0, -0.4, 0]}>
      <Part geo={BOX} pos={[0, -1.5, 0]} scale={[2.6, 0.3, 2]} color="#334155" />
      <Part geo={BOX} pos={[-0.9, 0, -0.3]} scale={[0.45, 3, 0.5]} color="#334155" />
      <Part geo={BOX} pos={[-0.3, 1.45, -0.2]} scale={[1.5, 0.45, 0.5]} color="#334155" />
      <Part geo={BOX} pos={[0.2, -0.55, 0]} scale={[1.7, 0.1, 1.3]} color="#94a3b8" />
      <Part geo={CYL} pos={[0.2, -1.2, 0]} scale={[0.25, 0.3, 0.25]} color="#fde68a" />
      <group ref={head}>
        <Part geo={CYL} pos={[0.2, 1.0, 0]} scale={[0.3, 1.5, 0.3]} color="#e2e8f0" />
        <Part geo={CYL} pos={[0.2, 1.95, 0]} scale={[0.2, 0.5, 0.2]} color="#0f172a" />
        {[-0.3, 0.2, 0.7].map((x, i) => <Part key={i} geo={CYL} pos={[x * 0.5 + 0.2, 0.15, 0]} scale={[0.1, 0.35 + i * 0.1, 0.1]} color="#d69e2e" />)}
      </group>
    </group>
  );
}

// ---------- WRAPPER ----------
class Boundary extends Component<{ fallback: ReactNode; children: ReactNode }, { err: boolean }> {
  state = { err: false };
  static getDerivedStateFromError() { return { err: true }; }
  render() { return this.state.err ? this.props.fallback : this.props.children; }
}

interface Props { experimentId: string; scene?: SceneSpec; height?: number; className?: string; }

export default function ThreeViewport({ experimentId, scene, height = 320, className = '' }: Props) {
  const spec = scene ?? resolveScene(experimentId);
  const isField = ['gram', 'blood', 'malaria', 'parasite'].includes(spec.kind);
  const cam: V3 = spec.kind === 'bloodgroup' ? [0, 4.2, 5.2] : isField ? [0, 0, 8] : [4.5, 2.5, 6.5];
  return (
    <div className={`relative w-full overflow-hidden rounded-xl bg-slate-900 ${className}`} style={{ height, touchAction: 'pan-y' }}>
      <Boundary fallback={<p className="p-4 text-sm text-white">3D is not supported on this phone. Switch to 2D view.</p>}>
        <Canvas
          key={spec.kind}
          dpr={[1, 1.5]}
          camera={{ position: cam, fov: 45 }}
          gl={{ antialias: false, powerPreference: 'low-power' }}
          shadows={false}
        >
          <ambientLight intensity={0.9} />
          <directionalLight position={[3, 5, 4]} intensity={1.1} />
          {spec.kind === 'microscope' && <Microscope focus={spec.focus} />}
          {spec.kind === 'gram' && <GramScene stage={spec.stage} />}
          {spec.kind === 'blood' && <BloodScene />}
          {spec.kind === 'malaria' && <MalariaScene stage={spec.stage} />}
          {spec.kind === 'parasite' && <ParasiteScene />}
          {spec.kind === 'bloodgroup' && <BloodGroupScene stage={spec.stage} pattern={spec.pattern} />}
          <OrbitControls enablePan={false} enableDamping={false} minDistance={3} maxDistance={12}
            autoRotate={spec.kind === 'microscope'} autoRotateSpeed={1.2}
            enableRotate={!isField} />
        </Canvas>
      </Boundary>
    </div>
  );
}
