// ADD THIS FILE: src/components/EnhancedPractical.tsx
import { lazy, Suspense, useState } from 'react';
import type { EnhancedPractical as EP } from '../data/enhancedPracticals';
const ThreeViewport = lazy(() => import('./ThreeViewport'));

export default function EnhancedPractical({ practical, onBack }: { practical: EP; onBack: () => void }) {
  const [i, setI] = useState(0);
  const [showViva, setShowViva] = useState(false);
  const step = practical.steps[i];
  const last = i === practical.steps.length - 1;
  return (
    <div className="mx-auto max-w-xl p-4">
      <button onClick={onBack} className="mb-2 text-sm text-teal-700 underline">Back to practicals</button>
      <h2 className="text-xl font-bold">{practical.title}</h2>
      <p className="text-sm text-slate-600">{practical.course}. {practical.objective}</p>

      <Suspense fallback={<div className="mt-3 flex h-80 items-center justify-center rounded-xl bg-slate-900 text-white">Loading 3D…</div>}>
        <ThreeViewport experimentId={practical.id} scene={step.scene} className="mt-3" />
      </Suspense>

      <div className="mt-3 flex gap-1" aria-label="Progress">
        {practical.steps.map((_, k) => (
          <span key={k} className={`h-1.5 flex-1 rounded ${k <= i ? 'bg-teal-600' : 'bg-slate-200'}`} />
        ))}
      </div>

      <h3 className="mt-3 font-semibold">Step {i + 1} of {practical.steps.length}: {step.title}</h3>
      <p className="mt-1">{step.instruction}</p>
      <p className="mt-2 rounded-lg bg-teal-50 p-3 text-sm text-teal-900"><b>Why:</b> {step.why}</p>

      <div className="mt-4 flex gap-2">
        <button disabled={i === 0} onClick={() => setI(i - 1)}
          className="flex-1 rounded-lg border border-slate-300 py-2 disabled:opacity-40">Back</button>
        {!last
          ? <button onClick={() => setI(i + 1)} className="flex-1 rounded-lg bg-teal-600 py-2 font-semibold text-white">Next step</button>
          : <button onClick={() => setShowViva(true)} className="flex-1 rounded-lg bg-teal-600 py-2 font-semibold text-white">Viva question</button>}
      </div>

      {showViva && (
        <div className="mt-3 rounded-lg bg-amber-50 p-3 text-sm">
          <p className="font-semibold">Viva: {practical.viva}</p>
          <p className="mt-2 text-slate-700"><b>In your region:</b> {practical.africaNote}</p>
        </div>
      )}
    </div>
  );
}
