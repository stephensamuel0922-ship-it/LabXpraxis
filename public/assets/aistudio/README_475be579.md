# LABLOCK
1. Paste your 55 experiments into `src/data/experiments.ts` (RAW array).
2. Set the real email in `src/config.ts`.
3. `npm install && npm run build` then deploy to Vercel (framework: Vite). `vercel.json` handles routing and security headers.
4. Test offline: `npm run preview`, load once, DevTools > Application > Service Workers > Offline, reload.
