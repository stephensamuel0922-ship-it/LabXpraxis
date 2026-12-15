import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { experiments } from '../data/experiments';

const KEY = 'lablock-progress'; // the only thing LABLOCK stores, on this device only
const VALID = new Set(experiments.map((e) => e.id));

interface Ctx { done: Set<string>; total: number; pct: number; toggle: (id: string) => void; markDone: (id: string) => void }
const C = createContext<Ctx | null>(null);

function load(): string[] {
  try {
    const v: unknown = JSON.parse(localStorage.getItem(KEY) || '[]');
    return Array.isArray(v) ? v.filter((x): x is string => typeof x === 'string' && VALID.has(x)) : [];
  } catch { return []; }
}

export function ProgressProvider({ children }: { children: ReactNode }) {
  const [list, setList] = useState<string[]>(load);
  useEffect(() => { try { localStorage.setItem(KEY, JSON.stringify(list)); } catch { /* storage blocked */ } }, [list]);
  const value = useMemo<Ctx>(() => {
    const total = experiments.length;
    return {
      done: new Set(list), total, pct: total ? Math.round((list.length / total) * 100) : 0,
      toggle: (id) => setList((l) => (l.includes(id) ? l.filter((x) => x !== id) : [...l, id])),
      markDone: (id) => setList((l) => (l.includes(id) ? l : [...l, id])),
    };
  }, [list]);
  return <C.Provider value={value}>{children}</C.Provider>;
}

export function useProgress() {
  const c = useContext(C);
  if (!c) throw new Error('ProgressProvider missing');
  return c;
}
