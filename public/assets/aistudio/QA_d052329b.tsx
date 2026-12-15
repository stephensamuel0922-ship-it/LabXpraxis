import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { experiments, qaFor } from '../data/experiments';
import { CATEGORIES, type Category } from '../types';
import { sanitize } from '../lib/safe';
import QAList from '../components/QAList';

export default function QAPage() {
  const [cat, setCat] = useState<Category | 'All'>('All');
  const [q, setQ] = useState('');
  const items = useMemo(() => {
    const s = q.trim().toLowerCase();
    return experiments
      .filter((e) => cat === 'All' || e.category === cat)
      .flatMap((e) => qaFor(e).map((x) => ({ ...x, lab: e.title })))
      .filter((x) => !s || x.q.toLowerCase().includes(s) || x.a.toLowerCase().includes(s));
  }, [cat, q]);
  return (
    <div className="page">
      <Link to="/" className="back">← All labs</Link>
      <div className="eyebrow">Revision</div>
      <h1 className="h1">Question bank ({items.length})</h1>
      <div className="g2">
        <input className="search" type="search" value={q} maxLength={60} placeholder="Search questions" aria-label="Search questions" onChange={(e) => setQ(sanitize(e.target.value))} />
        <select className="search" value={cat} aria-label="Category" onChange={(e) => setCat(e.target.value as Category | 'All')}>
          {(['All', ...CATEGORIES] as const).map((c) => <option key={c}>{c}</option>)}
        </select>
      </div>
      <div className="qa-gap"><QAList items={items} /></div>
    </div>
  );
}
