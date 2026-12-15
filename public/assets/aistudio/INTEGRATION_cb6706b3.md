# Merge steps

## 1. install
npm i three @react-three/fiber @react-three/drei
npm i -D vite-plugin-pwa @types/three
# React 18 project? use: npm i @react-three/fiber@8 @react-three/drei@9
# React 19 project? the latest versions above are correct.

## 2. index.html  (ADD THIS inside <head>)
<meta name="theme-color" content="#0f766e" />
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover" />
<link rel="apple-touch-icon" href="/icons/icon-192.png" />
<!-- manifest link is injected automatically at build time -->

## 3. src/App.tsx  (ADD THIS: three small edits, nothing deleted)

// (a) top of file
import InstallPrompt from './components/InstallPrompt';
import ExperimentViewport from './components/ExperimentViewport';
import EnhancedPractical from './components/EnhancedPractical';
import { enhancedPracticals } from './data/enhancedPracticals';

// (b) inside App(): state for the new practicals
const [enhancedId, setEnhancedId] = useState<string | null>(null);
const enhanced = enhancedPracticals.find(p => p.id === enhancedId);

// (c) in the returned JSX
{enhanced && <EnhancedPractical practical={enhanced} onBack={() => setEnhancedId(null)} />}
{!enhanced && (<>
  {/* ADD THIS above your existing experiment list */}
  <section className="p-4">
    <h2 className="mb-2 font-bold">3D guided practicals</h2>
    <div className="grid gap-2">
      {enhancedPracticals.map(p => (
        <button key={p.id} onClick={() => setEnhancedId(p.id)}
          className="rounded-xl border border-teal-200 bg-teal-50 p-3 text-left">
          <b>{p.title}</b><br /><span className="text-sm text-slate-600">{p.course}</span>
        </button>
      ))}
    </div>
  </section>
  {/* ...your existing experiment list / detail view stays exactly as is... */}
</>)}
<InstallPrompt />

// (d) in your detail view, wrap ONLY the image/canvas area:
// BEFORE:  <img src={exp.image} ... />
// AFTER:
<ExperimentViewport experimentId={exp.id /* or exp.name */}>
  <img src={exp.image} ... />   {/* your existing 2D area, untouched */}
</ExperimentViewport>

## 4. Test offline BEFORE deploying
npm run build && npx vite preview
# open the URL, wait for "Ready for offline use", then DevTools > Application > Service Workers > Offline
# reload and open several experiments plus a 3D one. Then deploy to Vercel as usual.
