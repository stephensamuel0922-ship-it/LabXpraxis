// REPLACE THIS FILE: src/components/DepartmentCard.tsx
// Prop names are my best guess. Rename them to match what your App passes in.
import type { ReactNode } from 'react';

interface Props {
  name: string;            // "Physics"
  subtitle: string;        // "Optics, Mechanics, Electricity"
  labCount: number;        // 6
  icon?: ReactNode;        // optional: keep your existing icon if you have one
  onClick?: () => void;
}

export default function DepartmentCard({ name, subtitle, labCount, icon, onClick }: Props) {
  return (
    <button type="button" onClick={onClick} className="sl-card">
      {icon && <span className="mb-2 text-slate-500" aria-hidden>{icon}</span>}
      <span className="sl-card-title">{name}</span>
      <span className="sl-card-sub">{subtitle}</span>
      <span className="sl-badge">{labCount} {labCount === 1 ? 'Lab' : 'Labs'}</span>
    </button>
  );
}
