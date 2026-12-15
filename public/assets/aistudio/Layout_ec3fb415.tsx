import { Link } from 'react-router-dom';
import { useProgress } from '../hooks/useProgress';
import { APP } from '../config';

export function Header() {
  const { done, total, pct } = useProgress();
  return (
    <header className="hdr">
      <Link to="/" className="brand-row">
        <img src="/icon-192.png" alt="" width={28} height={28} className="logo" />
        <span>
          <span className="brand">LABLOCK</span>
          <span className="brand-sub">Offline laboratory practicals</span>
        </span>
      </Link>
      <div className="prog">
        <div className="prog-row"><span>{done.size} of {total} labs complete</span><span>{pct}%</span></div>
        <progress max={Math.max(total, 1)} value={done.size} aria-label="Overall completion" />
      </div>
    </header>
  );
}

const LINKS: [string, string][] = [['/about', 'About'], ['/foundation', 'Foundation'], ['/privacy', 'Privacy'], ['/terms', 'Terms'], ['/contact', 'Contact']];

export function Footer() {
  return (
    <footer className="footer">
      <nav aria-label="Legal">{LINKS.map(([to, label]) => <Link key={to} to={to}>{label}</Link>)}</nav>
      <p>Founder: {APP.founder} | {APP.name} © {APP.year} | Offline First</p>
    </footer>
  );
}
