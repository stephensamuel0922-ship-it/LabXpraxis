import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { experiments } from '../data/experiments';
import { CATEGORIES, type Category } from '../types';
import { useProgress } from '../hooks/useProgress';
import { sanitize } from '../lib/safe';

const FILTERS: (Category | 'All')[] = ['All', ...CATEGORIES];

export default function Home() {
  const [cat, setCat] = useState<Category | 'All'>('All');
  const [q, setQ] = useState('');
  const { done } = useProgress();
  const list = useMemo(() => {
    const s = q.trim().toLowerCase();
    return experiments.filter((e) => (cat === 'All' || e.category === cat) && (!s || e.title.toLowerCase().includes(s)));
  }, [cat, q]);

  return (
    <div className="page">
      <div className="eyebrow">Academic departments</div>
      <h1 className="h1">Comprehensive laboratory curricula</h1>
      <Link to="/qa" className="btn btn-ghost qa-link">Question bank</Link>
      <input className="search" type="search" value={q} maxLength={60} placeholder="Search experiments"
        aria-label="Search experiments" onChange={(e) => setQ(sanitize(e.target.value))} />
      <div className="chips" role="group" aria-label="Filter by category">
        {FILTERS.map((c) => (
          <button key={c} className={`chip${cat === c ? ' on' : ''}`} aria-pressed={cat === c} onClick={() => setCat(c)}>{c}</button>
        ))}
      </div>
      {list.length === 0 && <p className="muted">No experiments match your search.</p>}
      <div className="grid">
        {list.map((e) => (
          <Link key={e.id} to={`/lab/${e.id}`} className="card">
            <span className="card-top">
              <span className="card-title">{e.title}</span>
              {done.has(e.id) && <span className="tick" aria-label="Completed">✓</span>}
            </span>
            <span className="card-sub">{e.category}</span>
            <span className="badges"><span className="badge">{e.level}</span><span className="badge">{e.minutes} min</span></span>
          </Link>
        ))}
      </div>
    </div>
  );
}
