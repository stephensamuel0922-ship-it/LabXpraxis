// ADD THIS FILE: src/components/InstallPrompt.tsx
import { useEffect, useState } from 'react';

interface BIPEvent extends Event {
  prompt: () => Promise<void>;
  userChoice: Promise<{ outcome: 'accepted' | 'dismissed' }>;
}

const DISMISS_KEY = 'scientia-install-dismissed';

export default function InstallPrompt() {
  const [evt, setEvt] = useState<BIPEvent | null>(null);
  const [hidden, setHidden] = useState(() => {
    try { return localStorage.getItem(DISMISS_KEY) === '1'; } catch { return false; }
  });
  const [offlineReady, setOfflineReady] = useState(false);
  const [online, setOnline] = useState(navigator.onLine);

  const standalone =
    window.matchMedia?.('(display-mode: standalone)').matches ||
    (navigator as unknown as { standalone?: boolean }).standalone === true;
  const isIOS = /iphone|ipad|ipod/i.test(navigator.userAgent);

  useEffect(() => {
    const onBIP = (e: Event) => { e.preventDefault(); setEvt(e as BIPEvent); };
    const on = () => setOnline(true);
    const off = () => setOnline(false);
    window.addEventListener('beforeinstallprompt', onBIP);
    window.addEventListener('online', on);
    window.addEventListener('offline', off);
    window.addEventListener('appinstalled', () => setEvt(null));
    // Service worker active => everything is cached
    navigator.serviceWorker?.ready.then(() => setOfflineReady(true)).catch(() => {});
    return () => {
      window.removeEventListener('beforeinstallprompt', onBIP);
      window.removeEventListener('online', on);
      window.removeEventListener('offline', off);
    };
  }, []);

  const dismiss = () => {
    setHidden(true);
    try { localStorage.setItem(DISMISS_KEY, '1'); } catch { /* ignore */ }
  };

  const install = async () => {
    if (!evt) return;
    await evt.prompt();
    const { outcome } = await evt.userChoice;
    if (outcome === 'accepted') setEvt(null); else dismiss();
  };

  return (
    <>
      {/* Small status pill: always visible, tells students they are safe offline */}
      <div
        className={`fixed top-2 right-2 z-50 rounded-full px-3 py-1 text-xs font-medium shadow ${
          online ? 'bg-teal-700 text-white' : 'bg-amber-500 text-slate-900'
        }`}
        role="status"
      >
        {!online ? 'Offline mode: all practicals work' : offlineReady ? 'Ready for offline use' : 'Saving for offline…'}
      </div>

      {!standalone && !hidden && (evt || isIOS) && (
        <div className="fixed bottom-3 left-3 right-3 z-50 mx-auto max-w-md rounded-xl bg-slate-900 p-4 text-white shadow-xl">
          <p className="font-semibold">Download once, learn forever offline</p>
          <p className="text-sm text-slate-300">0 data after install.</p>
          {isIOS && !evt ? (
            <p className="mt-2 text-sm">Tap Share, then “Add to Home Screen”.</p>
          ) : (
            <button onClick={install} className="mt-3 rounded-lg bg-teal-500 px-4 py-2 text-sm font-semibold text-slate-900">
              Install Scientia Lab
            </button>
          )}
          <button onClick={dismiss} className="ml-3 text-sm text-slate-400 underline">Not now</button>
        </div>
      )}
    </>
  );
}
