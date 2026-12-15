import type { QA } from '../types';

export default function QAList({ items }: { items: QA[] }) {
  if (!items.length) return <p className="muted">No questions yet.</p>;
  return (
    <div>
      {items.map((x, i) => (
        <details key={i}>
          <summary>{x.q}</summary>
          <p>{x.a}</p>
          {x.lab && <span className="card-sub">{x.lab}</span>}
        </details>
      ))}
    </div>
  );
}
