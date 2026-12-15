// ADD THIS FILE: src/components/ExperimentViewport.tsx
// Wraps your EXISTING 2D image area and adds a 2D / 3D toggle. 3D code loads only when tapped.
import { lazy, Suspense, useState, ReactNode } from 'react';
const ThreeViewport = lazy(() => import('./ThreeViewport'));

export default function ExperimentViewport({ experimentId, children }: { experimentId: string; children: ReactNode }) {
  const [mode, setMode] = useState<'2d' | '3d'>(() => {
    try { return (localStorage.getItem('scientia-view') as '2d' | '3d') || '2d'; } catch { return '2d'; }
  });
  const pick = (m: '2d' | '3d') => { setMode(m); try { localStorage.setItem('scientia-view', m); } catch { /* ignore */ } };
  const btn = (m: '2d' | '3d') =>
    `px-4 py-1.5 text-sm font-semibold rounded-full ${mode === m ? 'bg-teal-600 text-white' : 'text-slate-600'}`;
  return (
    <div>
      <div className="mb-2 inline-flex rounded-full bg-slate-100 p-1" role="tablist">
        <button role="tab" aria-selected={mode === '2d'} className={btn('2d')} onClick={() => pick('2d')}>2D</button>
        <button role="tab" aria-selected={mode === '3d'} className={btn('3d')} onClick={() => pick('3d')}>3D</button>
      </div>
      {mode === '2d' ? children : (
        <Suspense fallback={<div className="flex h-80 items-center justify-center rounded-xl bg-slate-900 text-white">Loading 3D…</div>}>
          <ThreeViewport experimentId={experimentId} />
        </Suspense>
      )}
    </div>
  );
}
