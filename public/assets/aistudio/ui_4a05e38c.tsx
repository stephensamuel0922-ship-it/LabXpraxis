import { Component, useState, type ReactNode } from 'react';

const PLACEHOLDER = 'data:image/svg+xml;utf8,' + encodeURIComponent(
  '<svg xmlns="http://www.w3.org/2000/svg" width="400" height="240"><rect width="400" height="240" fill="#f1f5f9"/><text x="200" y="125" font-family="sans-serif" font-size="14" fill="#94a3b8" text-anchor="middle">Image unavailable</text></svg>');

/** Any broken or missing image falls back to a placeholder. */
export function SafeImg({ src, alt, className }: { src?: string; alt: string; className?: string }) {
  const [bad, setBad] = useState(!src);
  return <img className={className} src={bad ? PLACEHOLDER : src} alt={alt} loading="lazy" onError={() => setBad(true)} />;
}

export function PageSkeleton() {
  return <div className="page" aria-busy="true"><div className="sk sk-title" /><div className="sk sk-card" /><div className="sk sk-card" /></div>;
}

/** Catches render errors so the user never sees a blank white screen. */
export class ErrorBoundary extends Component<{ children: ReactNode }, { err: boolean }> {
  state = { err: false };
  static getDerivedStateFromError() { return { err: true }; }
  render() {
    if (!this.state.err) return this.props.children;
    return (
      <div className="page">
        <h1 className="h1">Something went wrong</h1>
        <p className="muted">Your progress is safe. Reload to continue.</p>
        <button className="btn" onClick={() => window.location.assign('/')}>Reload LABLOCK</button>
      </div>
    );
  }
}
